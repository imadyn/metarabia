import { Location } from '@angular/common';
import { TestBed } from '@angular/core/testing';

jest.mock('sockjs-client', () => jest.fn().mockImplementation(() => ({})));
jest.mock('webstomp-client', () => ({
  over: jest.fn()
}));

import * as Stomp from 'webstomp-client';
import { AuthServerProvider } from 'app/core';
import { ChatService, WEBSOCKET_SEND_URL, WEBSOCKET_TOPIC_URL } from 'app/chat/chat.service';
import { Message } from 'app/shared/model/message.model';

describe('Service Tests', () => {
  describe('Chat Service', () => {
    let service: ChatService;
    let authServerProviderMock: { getToken: jest.Mock };
    let locationMock: { prepareExternalUrl: jest.Mock };
    let stompClientMock: {
      connected: boolean;
      connect: jest.Mock;
      subscribe: jest.Mock;
      send: jest.Mock;
      disconnect: jest.Mock;
    };
    let stompSubscriptionMock: { unsubscribe: jest.Mock };
    let subscriptionCallback: (frame: { body: string }) => void;

    beforeEach(() => {
      stompSubscriptionMock = {
        unsubscribe: jest.fn()
      };
      stompClientMock = {
        connected: false,
        connect: jest.fn((headers, onSuccess) => {
          stompClientMock.connected = true;
          onSuccess();
        }),
        subscribe: jest.fn((destination, callback) => {
          subscriptionCallback = callback;
          return stompSubscriptionMock;
        }),
        send: jest.fn(),
        disconnect: jest.fn(() => {
          stompClientMock.connected = false;
        })
      };
      (Stomp.over as jest.Mock).mockReturnValue(stompClientMock);

      authServerProviderMock = {
        getToken: jest.fn().mockReturnValue('test-jwt')
      };
      locationMock = {
        prepareExternalUrl: jest.fn(url => url)
      };

      TestBed.configureTestingModule({
        providers: [
          ChatService,
          { provide: AuthServerProvider, useValue: authServerProviderMock },
          { provide: Location, useValue: locationMock }
        ]
      });

      service = TestBed.get(ChatService);
    });

    afterEach(() => {
      service.disconnect();
      jest.clearAllMocks();
    });

    it('should not connect without a JWT token', () => {
      authServerProviderMock.getToken.mockReturnValue(null);

      service.connect();

      expect(Stomp.over).not.toHaveBeenCalled();
    });

    it('should connect with X-Authorization header, subscribe to /topic/chat and update connectionState', () => {
      const states: boolean[] = [];
      service.connectionState().subscribe(state => states.push(state));

      service.connect();

      expect(stompClientMock.connect).toHaveBeenCalledWith(
        { 'X-Authorization': 'Bearer test-jwt' },
        expect.any(Function),
        expect.any(Function)
      );
      expect(stompClientMock.subscribe).toHaveBeenCalledWith(WEBSOCKET_TOPIC_URL, expect.any(Function));
      expect(states).toEqual([false, true]);
    });

    it('should relay incoming JSON messages on receive()', () => {
      const received: Message[] = [];
      service.receive().subscribe(msg => received.push(msg));
      service.connect();

      const incoming: Message = { type: 'MESSAGE', from: 1, fromUserName: 'alice', message: 'Salam' };
      subscriptionCallback({ body: JSON.stringify(incoming) });

      expect(received).toEqual([incoming]);
    });

    it('should send messages to /app/chat', () => {
      service.connect();
      const outgoing: Message = { type: 'MESSAGE', from: 1, fromUserName: 'alice', message: 'Hello' };

      service.sendMessage(outgoing);

      expect(stompClientMock.send).toHaveBeenCalledWith(WEBSOCKET_SEND_URL, JSON.stringify(outgoing), {});
    });

    it('should unsubscribe, disconnect and set connectionState to false without reconnecting', () => {
      jest.useFakeTimers();
      const states: boolean[] = [];
      service.connectionState().subscribe(state => states.push(state));
      service.connect();

      service.disconnect();
      jest.runOnlyPendingTimers();

      expect(stompSubscriptionMock.unsubscribe).toHaveBeenCalledTimes(1);
      expect(stompClientMock.disconnect).toHaveBeenCalledTimes(1);
      expect(states[states.length - 1]).toBe(false);
      expect(Stomp.over).toHaveBeenCalledTimes(1);
      jest.useRealTimers();
    });
  });
});

import { Injectable } from '@angular/core';
import { Location } from '@angular/common';

import * as SockJS from 'sockjs-client';
import * as Stomp from 'webstomp-client';
import { AuthServerProvider } from 'app/core';
import { BehaviorSubject, Observable, Subject } from 'rxjs';
import { Message } from 'app/shared/model/message.model';

export const WEBSOCKET_URL = '/websocket/chat';
export const WEBSOCKET_SEND_URL = '/app/chat';
export const WEBSOCKET_TOPIC_URL = '/topic/chat';

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly reconnectDelayMs = 3000;
  private stompClient: Stomp.Client | null = null;
  private stompSubscription: Stomp.Subscription | null = null;
  private listenerSubject: Subject<Message> = new Subject<Message>();
  private connectedSubject: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  private isConnecting = false;
  private manuallyDisconnected = false;
  private reconnectTimer: any = null;

  constructor(private authServerProvider: AuthServerProvider, private location: Location) {}

  connect(): void {
    if ((this.stompClient && this.stompClient.connected) || this.isConnecting) {
      return;
    }

    const token = this.authServerProvider.getToken();
    if (!token) {
      return;
    }

    this.manuallyDisconnected = false;
    this.isConnecting = true;
    this.clearReconnectTimer();

    const url = this.location.prepareExternalUrl(WEBSOCKET_URL);
    this.stompClient = Stomp.over(new SockJS(url), { debug: false, protocols: ['v12.stomp'] });
    const headers: Stomp.ConnectionHeaders = {
      'X-Authorization': 'Bearer ' + token
    };

    this.stompClient.connect(
      headers,
      () => {
        this.isConnecting = false;
        if (this.manuallyDisconnected) {
          this.disconnect();
          return;
        }
        if (this.stompClient) {
          this.stompSubscription = this.stompClient.subscribe(WEBSOCKET_TOPIC_URL, (data: Stomp.Message) => {
            try {
              this.listenerSubject.next(JSON.parse(data.body));
            } catch (e) {}
          });
        }
        this.connectedSubject.next(true);
      },
      () => {
        this.isConnecting = false;
        this.stompSubscription = null;
        this.stompClient = null;
        this.connectedSubject.next(false);
        if (!this.manuallyDisconnected) {
          this.scheduleReconnect();
        }
      }
    );
  }

  disconnect(): void {
    this.manuallyDisconnected = true;
    this.isConnecting = false;
    this.clearReconnectTimer();

    if (this.stompSubscription) {
      try {
        this.stompSubscription.unsubscribe();
      } catch (e) {}
      this.stompSubscription = null;
    }

    const client = this.stompClient;
    this.stompClient = null;
    if (client && client.connected) {
      try {
        client.disconnect();
      } catch (e) {}
    }

    this.connectedSubject.next(false);
  }

  receive(): Observable<Message> {
    return this.listenerSubject.asObservable();
  }

  connectionState(): Observable<boolean> {
    return this.connectedSubject.asObservable();
  }

  sendMessage(msg: Message): void {
    if (this.stompClient && this.stompClient.connected) {
      this.stompClient.send(WEBSOCKET_SEND_URL, JSON.stringify(msg), {});
    }
  }

  private scheduleReconnect(): void {
    if (this.reconnectTimer || this.manuallyDisconnected) {
      return;
    }
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null;
      this.connect();
    }, this.reconnectDelayMs);
  }

  private clearReconnectTimer(): void {
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer);
      this.reconnectTimer = null;
    }
  }
}

export type MessageType = 'MESSAGE' | 'TYPING' | 'JOINED' | 'LEFT';

export interface Message {
  type: MessageType | string;
  from?: number;
  fromUserName?: string;
  message?: string | null;
}

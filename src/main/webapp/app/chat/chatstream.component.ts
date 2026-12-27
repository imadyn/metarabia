import { Component, ElementRef, OnDestroy, OnInit, ViewChild } from '@angular/core';
import { Subject, Subscription } from 'rxjs';
import { throttleTime } from 'rxjs/operators';
import { AccountService } from 'app/core';
import { ChatService } from 'app/chat/chat.service';
import { Message } from 'app/shared/model/message.model';

@Component({
  selector: 'jhi-chat-stream',
  templateUrl: './chatstream.component.html',
  styleUrls: ['./chatstream.component.scss']
})
export class ChatStreamComponent implements OnInit, OnDestroy {
  currentAccount: any;
  message = '';
  publishedMessage: Message[] = [];
  isConnected = false;
  showTypingIndicator = false;
  typingUser = '';
  @ViewChild('messageList', { static: false }) private messageListRef?: ElementRef;
  private subscriptions: Subscription = new Subscription();
  private typingSubject: Subject<void> = new Subject<void>();
  private typingHideTimer: any = null;

  constructor(private accountService: AccountService, private chatService: ChatService) {}

  ngOnInit(): void {
    this.accountService.identity().then(account => {
      this.currentAccount = account;
    });

    this.subscriptions.add(
      this.chatService.connectionState().subscribe(connected => {
        this.isConnected = connected;
      })
    );

    this.subscriptions.add(
      this.typingSubject.pipe(throttleTime(1500)).subscribe(() => {
        if (this.currentAccount) {
          this.chatService.sendMessage({
            type: 'TYPING',
            from: this.currentAccount.id,
            fromUserName: this.currentAccount.login,
            message: null
          });
        }
      })
    );

    this.subscriptions.add(
      this.chatService.receive().subscribe(message => {
        if (message.type === 'MESSAGE') {
          this.publishedMessage.push(message);
          if (this.typingUser && this.typingUser === message.fromUserName) {
            this.hideUserTypingIndicator();
          }
          setTimeout(() => this.scrollToBottom(), 0);
        } else if (message.type === 'TYPING' && message.fromUserName && (!this.currentAccount || message.fromUserName !== this.currentAccount.login)) {
          this.showUserTypingIndicator(message.fromUserName);
        }
      })
    );
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
    if (this.typingHideTimer) {
      clearTimeout(this.typingHideTimer);
      this.typingHideTimer = null;
    }
  }

  sendMessage(): void {
    const trimmed = this.message.trim();
    if (!trimmed || !this.currentAccount || !this.isConnected) {
      return;
    }
    const payload: Message = {
      type: 'MESSAGE',
      from: this.currentAccount.id,
      fromUserName: this.currentAccount.login,
      message: trimmed
    };
    this.chatService.sendMessage(payload);
    this.message = '';
  }

  onMessageInput(): void {
    if (this.isConnected && this.message.trim().length > 0) {
      this.typingSubject.next();
    }
  }

  showUserTypingIndicator(userName: string): void {
    if (this.typingHideTimer) {
      clearTimeout(this.typingHideTimer);
    }
    this.typingUser = userName;
    this.showTypingIndicator = true;
    this.typingHideTimer = setTimeout(() => {
      this.hideUserTypingIndicator();
    }, 2000);
  }

  hideUserTypingIndicator(): void {
    this.showTypingIndicator = false;
    this.typingUser = '';
    this.typingHideTimer = null;
  }

  isOwnMessage(msg: Message): boolean {
    return Boolean(this.currentAccount && msg.fromUserName === this.currentAccount.login);
  }

  trackElement(index: number): number {
    return index;
  }

  private scrollToBottom(): void {
    if (this.messageListRef && this.messageListRef.nativeElement) {
      const el = this.messageListRef.nativeElement;
      el.scrollTop = el.scrollHeight;
    }
  }
}

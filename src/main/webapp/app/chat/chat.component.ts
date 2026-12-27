import { Component, OnDestroy, OnInit } from '@angular/core';
import { Subscription } from 'rxjs';
import { AccountService } from 'app/core';
import { ChatService } from 'app/chat/chat.service';

@Component({
  selector: 'jhi-chat',
  templateUrl: './chat.component.html',
  styleUrls: ['./chat.component.scss']
})
export class ChatComponent implements OnInit, OnDestroy {
  currentAccount: any;
  isConnected = false;
  private subscriptions: Subscription = new Subscription();

  constructor(private accountService: AccountService, private chatService: ChatService) {}

  ngOnInit(): void {
    this.subscriptions.add(
      this.chatService.connectionState().subscribe(connected => {
        this.isConnected = connected;
      })
    );

    this.accountService.identity().then(account => {
      this.currentAccount = account;
      if (account) {
        this.chatService.connect();
      }
    });
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
    this.chatService.disconnect();
  }
}

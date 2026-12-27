import { Component, OnDestroy, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { JhiAlertService } from 'ng-jhipster';
import { Subscription } from 'rxjs';
import { filter } from 'rxjs/operators';
import { IUser, UserService } from 'app/core';
import { ChatService } from 'app/chat/chat.service';
import { Message } from 'app/shared/model/message.model';

@Component({
  selector: 'jhi-users',
  templateUrl: './users.component.html',
  styleUrls: ['./user.component.scss']
})
export class UsersComponent implements OnInit, OnDestroy {
  users: IUser[] = [];
  private subscriptions: Subscription = new Subscription();

  constructor(private userService: UserService, private alertService: JhiAlertService, private chatService: ChatService) {}

  ngOnInit(): void {
    this.subscriptions.add(
      this.chatService.receive().subscribe(message => {
        if (message.type === 'JOINED') {
          this.setUserStatus(message, true);
        } else if (message.type === 'LEFT') {
          this.setUserStatus(message, false);
        }
      })
    );

    this.subscriptions.add(
      this.chatService
        .connectionState()
        .pipe(filter(connected => connected))
        .subscribe(() => {
          this.initUserList();
        })
    );
  }

  ngOnDestroy(): void {
    this.subscriptions.unsubscribe();
  }

  initUserList(): void {
    this.userService
      .queryChat({
        page: 0,
        size: 100
      })
      .subscribe(
        (res: HttpResponse<IUser[]>) => {
          this.users = res.body || [];
        },
        res => this.onError(res)
      );
  }

  setUserStatus(message: Message, isOnline: boolean): void {
    const user = this.users.find(
      u => (message.fromUserName && u.login === message.fromUserName) || (message.from !== undefined && u.id === message.from)
    );
    if (user) {
      user.isOnline = isOnline;
    } else if (isOnline) {
      this.initUserList();
    }
  }

  getDisplayName(user: IUser): string {
    return user.firstName || user.lastName ? [user.firstName, user.lastName].filter(Boolean).join(' ') : user.login || '';
  }

  trackByUserId(index: number, item: IUser): any {
    return item.id || index;
  }

  private onError(error: any): void {
    const errMsg = error && error.message ? error.message : 'Failed to load chat users';
    this.alertService.error(errMsg, null, null);
  }
}

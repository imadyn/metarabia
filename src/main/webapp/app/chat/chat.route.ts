import { Routes } from '@angular/router';
import { UserRouteAccessService } from 'app/core';
import { ChatComponent } from 'app/chat/chat.component';

export const chatRoute: Routes = [
  {
    path: '',
    component: ChatComponent,
    data: {
      pageTitle: 'global.menu.chat',
      authorities: ['ROLE_USER']
    },
    canActivate: [UserRouteAccessService]
  }
];

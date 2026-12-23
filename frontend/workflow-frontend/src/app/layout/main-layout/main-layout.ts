import { Component, OnInit } from '@angular/core';
import {
  Router,
  RouterOutlet,
  RouterLink,
  RouterLinkActive,
} from '@angular/router';
import { NgFor, NgIf } from '@angular/common';
import { MatDividerModule } from '@angular/material/divider';

import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatMenuModule } from '@angular/material/menu';
import { MatBadgeModule } from '@angular/material/badge';

import { Auth } from '../../core/services/auth';
import { Notification } from '../../core/models/notification';
import { NotificationService } from '../../core/services/notification-service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    MatSidenavModule,
    MatToolbarModule,
    MatIconModule,
    MatButtonModule,
    MatMenuModule,
    MatBadgeModule,
    NgFor,
    NgIf,
    MatDividerModule,
  ],
  templateUrl: './main-layout.html',
  styleUrl: './main-layout.scss',
})
export class MainLayout implements OnInit {
  notifications: Notification[] = [];
  unreadCount = 0;
  userName = '';
  userEmail = '';
  userRole = '';

  constructor(
    private authService: Auth,
    private router: Router,
    private notificationService: NotificationService,
  ) {}

  ngOnInit(): void {
    this.userName = this.authService.getUserName();
    this.userEmail = this.authService.getUserEmail();
   const role = this.authService.getUserRole();

switch (role) {
  case 'ROLE_ADMIN':
    this.userRole = 'Admin';
    break;

  case 'ROLE_PROJECT_MANAGER':
    this.userRole = 'Project Manager';
    break;

  case 'ROLE_DEVELOPER':
    this.userRole = 'Developer';
    break;

  default:
    this.userRole = 'User';
}

    this.loadNotifications();
  }

  loadNotifications(): void {
    this.notificationService.getNotifications().subscribe({
      next: (data) => {
        this.notifications = data;
      },
      error: (error) => {
        console.error('Failed to load notifications', error);
      },
    });

    this.loadUnreadCount();
  }

  loadUnreadCount(): void {
    this.notificationService.getUnreadCount().subscribe({
      next: (count) => {
        this.unreadCount = count;
      },
      error: (error) => {
        console.error('Failed to load unread count', error);
      },
    });
  }

  markAsRead(notification: Notification): void {
    if (notification.read) {
      return;
    }

    this.notificationService.markAsRead(notification.id).subscribe({
      next: () => {
        notification.read = true;
        this.loadUnreadCount();
      },
      error: (error) => {
        console.error('Failed to mark notification as read', error);
      },
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}

import { Component, inject, effect, signal } from '@angular/core';
import { CommonModule } from '@angular/common';

import {
  RouterOutlet,
  RouterLink,
  RouterLinkActive
} from '@angular/router';

import {
  LucideAngularModule,
  ShieldCheck,
  LayoutDashboard,
  ClipboardList,
  Bell,
  ChevronDown
} from 'lucide-angular';

import { AuthService } from './core/auth/auth.service';
import { NotificationService } from './core/notifications/notification.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    LucideAngularModule
  ],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  readonly ShieldCheck = ShieldCheck;
  readonly LayoutDashboard = LayoutDashboard;
  readonly ClipboardList = ClipboardList;
  readonly Bell = Bell;
  readonly ChevronDown = ChevronDown;

  readonly auth = inject(AuthService);
  readonly notificationService = inject(NotificationService);

  readonly notificationsOpen = signal(false);

  constructor() {
    effect(() => {
      if (this.auth.user()) {
        this.notificationService.connect();
      } else {
        this.notificationService.disconnect();
        this.notificationsOpen.set(false);
      }
    });
  }

  toggleNotifications(): void {
    this.notificationsOpen.update(value => !value);

    if (this.notificationsOpen()) {
      this.notificationService.markAsRead();
    }
  }
}

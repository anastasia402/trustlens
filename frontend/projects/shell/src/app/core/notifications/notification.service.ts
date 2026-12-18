import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Client } from '@stomp/stompjs';

import { AuthService } from '../auth/auth.service';
import { API_URL, WS_URL } from '../config/api.config';

import {
  Notification,
  NotificationPage
} from './notification.models';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {
  private readonly http = inject(HttpClient);
  private readonly auth = inject(AuthService);

  private client: Client | null = null;

  private readonly items = signal<Notification[]>([]);
  private readonly connection = signal(false);
  private readonly newCount = signal(0);

  readonly notifications = this.items.asReadonly();
  readonly connected = this.connection.asReadonly();
  readonly unreadCount = this.newCount.asReadonly();

  connect(): void {
    if (this.client?.active || !this.auth.getToken()) {
      return;
    }

    const client = new Client({
      brokerURL: WS_URL,
      reconnectDelay: 5000,
      heartbeatIncoming: 10000,
      heartbeatOutgoing: 10000
    });

    this.client = client;

    client.beforeConnect = async () => {
      const token = this.auth.getToken();

      if (!token || this.client !== client) {
        void client.deactivate();
        return;
      }

      client.connectHeaders = {
        Authorization: `Bearer ${token}`
      };
    };

    client.onConnect = () => {
      if (this.client !== client) return;

      this.connection.set(true);

      client.subscribe('/topic/notifications', message => {
        if (this.client !== client) return;

        try {
          const notification: Notification =
            JSON.parse(message.body);

          this.receive(notification);
        } catch {
          console.error('Invalid notification received.');
        }
      });

      this.loadHistory();
    };

    client.onWebSocketClose = () => {
      if (this.client === client) {
        this.connection.set(false);
      }
    };

    client.onStompError = () => {
      if (this.client === client) {
        this.connection.set(false);
      }
    };

    this.loadHistory();
    client.activate();
  }

  disconnect(): void {
    const client = this.client;

    this.client = null;

    if (client) {
      void client.deactivate();
    }

    this.connection.set(false);
    this.items.set([]);
    this.newCount.set(0);
  }

  markAsRead(): void {
    this.newCount.set(0);
  }

  private loadHistory(): void {
    const client = this.client;

    this.http.get<NotificationPage>(
      `${API_URL}/notifications`,
      {
        params: {
          page: 0,
          size: 20
        }
      }
    ).subscribe({
      next: response => {
        if (this.client !== client) return;

        this.items.update(current =>
          this.merge(current, response.content)
        );
      },
      error: () => {
        console.error('Unable to load notifications.');
      }
    });
  }

  private receive(notification: Notification): void {
    const exists = this.items().some(
      item => item.eventId === notification.eventId
    );

    if (exists) return;

    this.items.update(current =>
      this.merge([notification], current)
    );

    this.newCount.update(count => count + 1);
  }

  private merge(
    first: Notification[],
    second: Notification[]
  ): Notification[] {
    const unique = new Map<string, Notification>();

    for (const item of [...first, ...second]) {
      unique.set(item.eventId, item);
    }

    return [...unique.values()]
      .sort((a, b) =>
        Date.parse(b.createdAt) - Date.parse(a.createdAt)
      )
      .slice(0, 20);
  }
}

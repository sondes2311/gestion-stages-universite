import { Injectable, inject } from '@angular/core';

import { HttpClient } from '@angular/common/http';

import { Observable } from 'rxjs';

import {
  Notification,
  NotificationCount
} from '../models/notification.model';


@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly http = inject(HttpClient);

  private readonly apiUrl = '/api/notifications';


  // Get current user's notifications
  findAll(): Observable<Notification[]> {

    return this.http.get<Notification[]>(
      this.apiUrl
    );
  }


  // Count unread notifications
  countUnread(): Observable<NotificationCount> {

    return this.http.get<NotificationCount>(
      `${this.apiUrl}/unread/count`
    );
  }


  // Mark a notification as read
  markAsRead(id: number): Observable<Notification> {

    return this.http.put<Notification>(
      `${this.apiUrl}/${id}/read`,
      null
    );
  }


  // Mark all notifications as read
  markAllAsRead(): Observable<void> {

    return this.http.put<void>(
      `${this.apiUrl}/read-all`,
      null
    );
  }


  // Delete a notification
  delete(id: number): Observable<void> {

    return this.http.delete<void>(
      `${this.apiUrl}/${id}`
    );
  }
}

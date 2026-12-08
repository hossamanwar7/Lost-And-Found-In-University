package Controller;

import Service.NotificationService;
import  model.Notification;

import java.util.List;

public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {

        if (notificationService == null) {
            throw new IllegalArgumentException(
                    "NotificationService cannot be null"
            );
        }

        this.notificationService = notificationService;
    }

    // Get all notifications for a user
    public List<Notification> getMyNotifications(int userId) {

        return notificationService.getMyNotifications(userId);
    }

    // Get unread notifications
    public List<Notification> getUnread(int userId) {

        return notificationService.getUnread(userId);
    }

    // Get unread notifications count
    public int countUnread(int userId) {

        return notificationService.countUnread(userId);
    }

    // Mark one notification as read
    public void markAsRead(int notificationId, int userId) {

        notificationService.markAsRead(notificationId, userId);
    }

    // Mark all notifications as read
    public int markAllAsRead(int userId) {

        return notificationService.markAllAsRead(userId);
    }

    // Delete a notification
    public void delete(int notificationId, int userId) {

        notificationService.delete(notificationId, userId);
    }
}
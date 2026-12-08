package Service;

import dao.ItemDAO;
import dao.NotificationDAO;
import dao.UserDAO;

import model.Notification;

import java.sql.Connection;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;

public class NotificationService {

    private static final int TITLE_MAX = 50;
    private static final int MESSAGE_MAX = 200;

    private final TransactionManager tx;
    private final ValidationService validator = new ValidationService();

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final UserDAO userDAO = new UserDAO();
    private final ItemDAO itemDAO = new ItemDAO();

    public NotificationService(TransactionManager tx) {
        this.tx = tx;
    }

    // ---------------------------------------------------------------
    // 1) Create
    // ---------------------------------------------------------------

    /* Standalone: opens its own transaction. */
    public Notification send(int userId, int itemId, String title, String message) {
        return tx.execute(con -> send(con, userId, itemId, title, message));
    }

    /*
     * Joins the transaction of the caller (e.g. ClaimService), so the notification
     * is saved or rolled back together with the operation that triggered it.
     */
    public Notification send(Connection con, int userId, int itemId, String title, String message) {
        validator.validatePositiveId(userId, "User ID");
        validator.validatePositiveId(itemId, "Item ID");
        validator.validateRequired(title, "Title");

        userDAO.findById(con, userId)
                .orElseThrow(() -> new NotFoundException("User not found: " + userId));

        itemDAO.findById(con, itemId)
                .orElseThrow(() -> new NotFoundException("Item not found: " + itemId));

        Notification notification = new Notification(
                userId,
                itemId,
                truncate(title.trim(), TITLE_MAX),
                message == null ? null : truncate(message, MESSAGE_MAX)
        );

        notificationDAO.insert(con, notification);
        return notification;
    }

    /* Same notification to several users (duplicates are removed). */
    public void sendToMany(
            Connection con,
            Collection<Integer> userIds,
            int itemId,
            String title,
            String message
    ) {
        validator.validateNotNull(userIds, "Users");

        for (Integer userId : new LinkedHashSet<>(userIds)) {
            send(con, userId, itemId, title, message);
        }
    }

    // ---------------------------------------------------------------
    // 2) Read
    // ---------------------------------------------------------------

    public List<Notification> getMyNotifications(int userId) {
        validator.validatePositiveId(userId, "User ID");
        return tx.execute(con -> notificationDAO.findByUserId(con, userId));
    }

    public List<Notification> getUnread(int userId) {
        validator.validatePositiveId(userId, "User ID");
        return tx.execute(con -> notificationDAO.findUnreadByUserId(con, userId));
    }

    /*For the badge number next to the bell icon. */
    public int countUnread(int userId) {
        validator.validatePositiveId(userId, "User ID");
        return tx.execute(con -> notificationDAO.countUnreadByUserId(con, userId));
    }

    // ---------------------------------------------------------------
    // 3) Mark as read / delete (owner only)
    // ---------------------------------------------------------------

    public void markAsRead(int notificationId, int userId) {
        validator.validatePositiveId(notificationId, "Notification ID");
        validator.validatePositiveId(userId, "User ID");

        tx.run(con -> {
            Notification n = loadOwned(con, notificationId, userId);

            if (!n.isRead()) {
                notificationDAO.markAsRead(con, notificationId);
            }
        });
    }

    /* Returns how many notifications were changed. */
    public int markAllAsRead(int userId) {
        validator.validatePositiveId(userId, "User ID");
        return tx.execute(con -> notificationDAO.markAllAsRead(con, userId));
    }

    public void delete(int notificationId, int userId) {
        validator.validatePositiveId(notificationId, "Notification ID");
        validator.validatePositiveId(userId, "User ID");

        tx.run(con -> {
            loadOwned(con, notificationId, userId);
            notificationDAO.deleteById(con, notificationId);
        });
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private Notification loadOwned(Connection con, int notificationId, int userId) {
        Notification n = notificationDAO.findById(con, notificationId)
                .orElseThrow(() -> new NotFoundException("Notification not found: " + notificationId));

        if (n.getUserID() != userId) {
            throw new ServiceException("This notification doesn't belong to you.");
        }

        return n;
    }

    /*
     * Title is 50 chars and Message is 200 in the DB:
     * a long item name must never break the insert.
     */
    private String truncate(String text, int max) {

        return text.length() <= max ? text : text.substring(0, max);
    }
}
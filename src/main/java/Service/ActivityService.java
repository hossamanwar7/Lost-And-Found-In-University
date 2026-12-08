
        package Service;

import dao.ClaimDAO;
import dao.FoundReportDAO;
import dao.LostReportDAO;
import dao.NotificationDAO;
import dao.UserDAO;

import model.Claim;
import model.FoundReport;
import model.LostReport;
import model.Notification;
import model.User;

import java.util.List;

public class ActivityService {

    private final UserDAO userDAO;
    private final LostReportDAO lostReportDAO;
    private final FoundReportDAO foundReportDAO;
    private final ClaimDAO claimDAO;
    private final NotificationDAO notificationDAO;

    private final TransactionManager transactionManager;
    private final ValidationService validationService;

    public ActivityService(
            UserDAO userDAO,
            LostReportDAO lostReportDAO,
            FoundReportDAO foundReportDAO,
            ClaimDAO claimDAO,
            NotificationDAO notificationDAO,
            TransactionManager transactionManager,
            ValidationService validationService
    ) {
        if (userDAO == null ||
                lostReportDAO == null ||
                foundReportDAO == null ||
                claimDAO == null ||
                notificationDAO == null ||
                transactionManager == null ||
                validationService == null) {

            throw new IllegalArgumentException(
                    "ActivityService dependencies cannot be null."
            );
        }

        this.userDAO = userDAO;
        this.lostReportDAO = lostReportDAO;
        this.foundReportDAO = foundReportDAO;
        this.claimDAO = claimDAO;
        this.notificationDAO = notificationDAO;
        this.transactionManager = transactionManager;
        this.validationService = validationService;
    }

    // Get all activity belonging to a specific user
    public ActivitySummary getMyActivity(int userID) {

        validationService.validatePositiveId(userID, "User ID");

        return transactionManager.execute(con -> {

            // 1. Find user
            User user = userDAO.findById(con, userID)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found.")
                    );

            // 2. Check whether user is active
            if (!user.isActive()) {
                throw new IllegalStateException(
                        "Inactive users cannot access their activity."
                );
            }

            // 3. Get user's lost reports
            List<LostReport> lostReports =
                    lostReportDAO.findByUserId(con, userID);

            // 4. Get user's found reports
            List<FoundReport> foundReports =
                    foundReportDAO.findByUserId(con, userID);

            // 5. Get claims submitted by this user
            List<Claim> claims =
                    claimDAO.findByClaimantUserId(con, userID);

            // 6. Get user's notifications
            List<Notification> notifications =
                    notificationDAO.findByUserId(con, userID);

            // 7. Count unread notifications
            int unreadNotifications =
                    notificationDAO.countUnreadByUserId(con, userID);

            // 8. Return activity summary
            return new ActivitySummary(
                    lostReports,
                    foundReports,
                    claims,
                    notifications,
                    unreadNotifications
            );
        });
    }

    // DTO containing all user activity
    public static final class ActivitySummary {

        private final List<LostReport> lostReports;
        private final List<FoundReport> foundReports;
        private final List<Claim> claims;
        private final List<Notification> notifications;
        private final int unreadNotifications;

        public ActivitySummary(
                List<LostReport> lostReports,
                List<FoundReport> foundReports,
                List<Claim> claims,
                List<Notification> notifications,
                int unreadNotifications
        ) {
            this.lostReports = List.copyOf(lostReports);
            this.foundReports = List.copyOf(foundReports);
            this.claims = List.copyOf(claims);
            this.notifications = List.copyOf(notifications);
            this.unreadNotifications = unreadNotifications;
        }

        public List<LostReport> getLostReports() {
            return lostReports;
        }

        public List<FoundReport> getFoundReports() {
            return foundReports;
        }

        public List<Claim> getClaims() {
            return claims;
        }

        public List<Notification> getNotifications() {
            return notifications;
        }

        public int getUnreadNotifications() {
            return unreadNotifications;
        }

        public int getLostReportsCount() {
            return lostReports.size();
        }

        public int getFoundReportsCount() {
            return foundReports.size();
        }

        public int getClaimsCount() {
            return claims.size();
        }

        public int getNotificationsCount() {
            return notifications.size();
        }

        // Count only claims whose status is Pending
        public int getPendingClaimsCount() {
            return (int) claims.stream()
                    .filter(claim ->
                            "Pending".equalsIgnoreCase(
                                    claim.getClaimStatus()
                            )
                    )
                    .count();
        }
    }
}

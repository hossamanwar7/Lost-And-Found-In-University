
        package Service;

import dao.UserDAO;
import dao.RoleDAO;
import dao.ItemDAO;
import dao.LostReportDAO;
import dao.FoundReportDAO;
import dao.ClaimDAO;

import model.User;
import model.Role;
import model.Claim;

import java.util.List;

public class DashboardService {

    private final UserDAO userDAO;
    private final RoleDAO roleDAO;
    private final ItemDAO itemDAO;
    private final LostReportDAO lostReportDAO;
    private final FoundReportDAO foundReportDAO;
    private final ClaimDAO claimDAO;

    private final ActivityService activityService;
    private final TransactionManager transactionManager;
    private final ValidationService validationService;

    public DashboardService(
            UserDAO userDAO,
            RoleDAO roleDAO,
            ItemDAO itemDAO,
            LostReportDAO lostReportDAO,
            FoundReportDAO foundReportDAO,
            ClaimDAO claimDAO,
            ActivityService activityService,
            TransactionManager transactionManager,
            ValidationService validationService
    ) {
        if (userDAO == null ||
                roleDAO == null ||
                itemDAO == null ||
                lostReportDAO == null ||
                foundReportDAO == null ||
                claimDAO == null ||
                activityService == null ||
                transactionManager == null ||
                validationService == null) {

            throw new IllegalArgumentException(
                    "DashboardService dependencies cannot be null."
            );
        }

        this.userDAO = userDAO;
        this.roleDAO = roleDAO;
        this.itemDAO = itemDAO;
        this.lostReportDAO = lostReportDAO;
        this.foundReportDAO = foundReportDAO;
        this.claimDAO = claimDAO;

        this.activityService = activityService;
        this.transactionManager = transactionManager;
        this.validationService = validationService;
    }

    // =====================================
    // USER DASHBOARD
    // =====================================

    public UserDashboard getUserDashboard(int userID) {

        validationService.validatePositiveId(userID, "User ID");

        ActivityService.ActivitySummary activity =
                activityService.getMyActivity(userID);

        return new UserDashboard(
                activity.getLostReportsCount(),
                activity.getFoundReportsCount(),
                activity.getClaimsCount(),
                activity.getPendingClaimsCount(),
                activity.getUnreadNotifications()
        );
    }

    // =====================================
    // ADMIN DASHBOARD
    // =====================================

    public AdminDashboard getAdminDashboard(int adminID) {

        validationService.validatePositiveId(adminID, "Admin ID");

        return transactionManager.execute(con -> {

            User admin = userDAO.findById(con, adminID)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Admin not found.")
                    );

            if (!admin.isActive()) {
                throw new IllegalStateException(
                        "Inactive accounts cannot access Admin Dashboard."
                );
            }

            Role role = roleDAO.findById(con, admin.getRoleID())
                    .orElseThrow(() ->
                            new IllegalStateException("User role not found.")
                    );

            if (!"Admin".equalsIgnoreCase(role.getRoleName())) {
                throw new SecurityException(
                        "Access denied. Admin privileges are required."
                );
            }

            int totalUsers = userDAO.findAll(con).size();

            int totalItems = itemDAO.findAll(con).size();

            int totalLostReports =
                    lostReportDAO.findAll(con).size();

            int totalFoundReports =
                    foundReportDAO.findAll(con).size();

            List<Claim> claims = claimDAO.findAll(con);

            int totalClaims = claims.size();

            int pendingClaims =
                    countClaimsByStatus(claims, "Pending");

            int approvedClaims =
                    countClaimsByStatus(claims, "Approved");

            int rejectedClaims =
                    countClaimsByStatus(claims, "Rejected");

            return new AdminDashboard(
                    totalUsers,
                    totalItems,
                    totalLostReports,
                    totalFoundReports,
                    totalClaims,
                    pendingClaims,
                    approvedClaims,
                    rejectedClaims
            );
        });
    }

    // =====================================
    // COUNT CLAIMS BY STATUS
    // =====================================

    private int countClaimsByStatus(
            List<Claim> claims,
            String status
    ) {

        return (int) claims.stream()
                .filter(claim ->
                        status.equalsIgnoreCase(claim.getClaimStatus())
                )
                .count();
    }

    // =====================================
    // USER DASHBOARD DTO
    // =====================================

    public static final class UserDashboard {

        private final int lostReportsCount;
        private final int foundReportsCount;
        private final int claimsCount;
        private final int pendingClaimsCount;
        private final int unreadNotificationsCount;

        public UserDashboard(
                int lostReportsCount,
                int foundReportsCount,
                int claimsCount,
                int pendingClaimsCount,
                int unreadNotificationsCount
        ) {
            this.lostReportsCount = lostReportsCount;
            this.foundReportsCount = foundReportsCount;
            this.claimsCount = claimsCount;
            this.pendingClaimsCount = pendingClaimsCount;
            this.unreadNotificationsCount = unreadNotificationsCount;
        }

        public int getLostReportsCount() {
            return lostReportsCount;
        }

        public int getFoundReportsCount() {
            return foundReportsCount;
        }

        public int getClaimsCount() {
            return claimsCount;
        }

        public int getPendingClaimsCount() {
            return pendingClaimsCount;
        }

        public int getUnreadNotificationsCount() {
            return unreadNotificationsCount;
        }

        public int getTotalReportsCount() {
            return lostReportsCount + foundReportsCount;
        }
    }

    // =====================================
    // ADMIN DASHBOARD DTO
    // =====================================

    public static final class AdminDashboard {

        private final int totalUsers;
        private final int totalItems;
        private final int totalLostReports;
        private final int totalFoundReports;
        private final int totalClaims;
        private final int pendingClaims;
        private final int approvedClaims;
        private final int rejectedClaims;

        public AdminDashboard(
                int totalUsers,
                int totalItems,
                int totalLostReports,
                int totalFoundReports,
                int totalClaims,
                int pendingClaims,
                int approvedClaims,
                int rejectedClaims
        ) {
            this.totalUsers = totalUsers;
            this.totalItems = totalItems;
            this.totalLostReports = totalLostReports;
            this.totalFoundReports = totalFoundReports;
            this.totalClaims = totalClaims;
            this.pendingClaims = pendingClaims;
            this.approvedClaims = approvedClaims;
            this.rejectedClaims = rejectedClaims;
        }

        public int getTotalUsers() {
            return totalUsers;
        }

        public int getTotalItems() {
            return totalItems;
        }

        public int getTotalLostReports() {
            return totalLostReports;
        }

        public int getTotalFoundReports() {
            return totalFoundReports;
        }

        public int getTotalClaims() {
            return totalClaims;
        }

        public int getPendingClaims() {
            return pendingClaims;
        }

        public int getApprovedClaims() {
            return approvedClaims;
        }

        public int getRejectedClaims() {
            return rejectedClaims;
        }
    }
}

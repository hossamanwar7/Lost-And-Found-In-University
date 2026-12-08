package Service;

import dao.UserDAO;
import dao.RoleDAO;
import dao.ItemDAO;
import dao.LostReportDAO;
import dao.FoundReportDAO;
import dao.ClaimDAO;
import dao.AdminDAO;

import model.User;
import model.Item;
import model.LostReport;
import model.FoundReport;
import model.Claim;
import model.Role;

import java.time.LocalDateTime;
import java.sql.Connection;

import java.util.List;
import java.util.Map;
import java.sql.SQLException ;

public class AdminService {

    private final TransactionManager tx;

    private final UserDAO userDAO;
    private final RoleDAO roleDAO;
    private final ItemDAO itemDAO;
    private final LostReportDAO lostReportDAO;
    private final FoundReportDAO foundReportDAO;
    private final ClaimDAO claimDAO;

    private final AdminDAO adminDAO;

    public AdminService(
            TransactionManager tx,
            UserDAO userDAO,
            RoleDAO roleDAO,
            ItemDAO itemDAO,
            LostReportDAO lostReportDAO,
            FoundReportDAO foundReportDAO,
            ClaimDAO claimDAO
    ) {

        this.tx = tx;

        this.userDAO = userDAO;
        this.roleDAO = roleDAO;
        this.itemDAO = itemDAO;
        this.lostReportDAO = lostReportDAO;
        this.foundReportDAO = foundReportDAO;
        this.claimDAO = claimDAO;

        this.adminDAO = new AdminDAO();
    }

    // =========================================
    // ADMIN AUTHORIZATION
    // =========================================

    private void requireAdmin(
            Connection con,
            int adminID
    ) {

        User admin = userDAO.findById(con, adminID)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Admin user not found."
                        )
                );

        if (!admin.isActive()) {

            throw new IllegalStateException(
                    "This account is inactive."
            );
        }

        Role role = roleDAO.findById(con, admin.getRoleID())
                .orElseThrow(() ->
                        new IllegalStateException(
                                "User role not found."
                        )
                );

        if (!"Admin".equalsIgnoreCase(role.getRoleName())) {

            throw new SecurityException(
                    "Access denied. Admin privileges are required."
            );
        }
    }

    // =========================================
    // DASHBOARD STATISTICS
    // =========================================

    public Map<String, Integer> getStatistics(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            try {
                return adminDAO.getStatistics(con);

            } catch (SQLException e) {

                throw new RuntimeException(
                        "Failed to load dashboard statistics.",
                        e
                );
            }
        });
    }
    // =========================================
    // ADMIN DATA VIEWER
    // =========================================

    public List<String> getAllowedTables(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            return adminDAO.getAllowedTables();
        });
    }

    public AdminDAO.TableData getTableData(
            int adminID,
            String tableName
    ) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            try {

                return adminDAO.getTableData(
                        con,
                        tableName
                );

            } catch (SQLException e) {

                throw new RuntimeException(
                        "Failed to load table data.",
                        e
                );
            }
        });
    }

    // =========================================
    // USERS MANAGEMENT
    // =========================================

    public List<UserSummary> getAllUsers(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            List<User> users = userDAO.findAll(con);

            return users.stream()
                    .map(UserSummary::new)
                    .toList();
        });
    }

    public UserSummary getUserById(
            int adminID,
            int targetUserID
    ) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            if (targetUserID <= 0) {

                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            User user = userDAO.findById(con, targetUserID)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "User not found."
                            )
                    );

            return new UserSummary(user);
        });
    }

    public void deactivateUser(
            int adminID,
            int targetUserID
    ) {

        tx.run(con -> {

            requireAdmin(con, adminID);

            if (targetUserID <= 0) {

                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            if (adminID == targetUserID) {

                throw new IllegalArgumentException(
                        "You cannot deactivate your own account."
                );
            }

            User targetUser = userDAO.findById(con, targetUserID)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "User not found."
                            )
                    );

            if (!targetUser.isActive()) {

                throw new IllegalStateException(
                        "User account is already inactive."
                );
            }

            userDAO.deactivate(con, targetUserID);
        });
    }

    public void activateUser(
            int adminID,
            int targetUserID
    ) {

        tx.run(con -> {

            requireAdmin(con, adminID);

            if (targetUserID <= 0) {

                throw new IllegalArgumentException(
                        "Invalid user ID."
                );
            }

            User targetUser = userDAO.findById(con, targetUserID)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "User not found."
                            )
                    );

            if (targetUser.isActive()) {

                throw new IllegalStateException(
                        "User account is already active."
                );
            }

            userDAO.activate(con, targetUserID);
        });
    }

    // =========================================
    // ITEMS MANAGEMENT
    // =========================================

    public List<Item> getAllItems(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            return itemDAO.findAll(con);
        });
    }

    // =========================================
    // LOST REPORTS MANAGEMENT
    // =========================================

    public List<LostReport> getAllLostReports(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            return lostReportDAO.findAll(con);
        });
    }

    // =========================================
    // FOUND REPORTS MANAGEMENT
    // =========================================

    public List<FoundReport> getAllFoundReports(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            return foundReportDAO.findAll(con);
        });
    }

    // =========================================
    // CLAIMS MANAGEMENT
    // =========================================

    public List<Claim> getAllClaims(int adminID) {

        return tx.execute(con -> {

            requireAdmin(con, adminID);

            return claimDAO.findAll(con);
        });
    }

    // =========================================
    // SAFE USER DTO
    // =========================================

    public static class UserSummary {

        private final int userID;
        private final int roleID;
        private final String fullName;
        private final String email;
        private final String phone;
        private final boolean active;
        private final LocalDateTime createdAt;

        public UserSummary(User user) {

            this.userID = user.getUserID();
            this.roleID = user.getRoleID();
            this.fullName = user.getFullName();
            this.email = user.getEmail();
            this.phone = user.getPhone();
            this.active = user.isActive();
            this.createdAt = user.getCreatedAt();
        }

        public int getUserID() {
            return userID;
        }

        public int getRoleID() {
            return roleID;
        }

        public String getFullName() {
            return fullName;
        }

        public String getEmail() {
            return email;
        }

        public String getPhone() {
            return phone;
        }

        public boolean isActive() {
            return active;
        }

        public LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}
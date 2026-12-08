package Service;

import dao.UserDAO;
import model.User;

import java.util.Optional;

public class UserService {

    private final UserDAO userDAO;
    private final TransactionManager transactionManager;
    private final ValidationService validationService;

    public UserService(
            UserDAO userDAO,
            TransactionManager transactionManager,
            ValidationService validationService
    ) {
        this.userDAO = userDAO;
        this.transactionManager = transactionManager;
        this.validationService = validationService;
    }

    // =====================================
    // Get User Profile
    // =====================================

    public UserProfile getProfile(int userID) {

        validationService.validatePositiveId(userID, "User ID");

        return transactionManager.execute(con -> {

            User user = userDAO.findById(con, userID)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found.")
                    );

            return mapToProfile(user);
        });
    }

    // =====================================
    // Update User Profile
    // =====================================

    public UserProfile updateProfile(
            int userID,
            String fullName,
            String phone
    ) {

        validationService.validatePositiveId(userID, "User ID");
        validationService.validateRequired(fullName, "Full Name");
        validationService.validatePhoneOptional(phone);

        return transactionManager.execute(con -> {

            User user = userDAO.findById(con, userID)
                    .orElseThrow(() ->
                            new IllegalArgumentException("User not found.")
                    );

            if (!user.isActive()) {
                throw new IllegalStateException(
                        "Inactive users cannot update their profile."
                );
            }

            // Update allowed profile fields only
            user.setFullName(fullName.trim());

            user.setPhone(
                    phone == null || phone.isBlank()
                            ? null
                            : phone.trim()
            );

            userDAO.update(con, user);

            return mapToProfile(user);
        });
    }

    // =====================================
    // Get User By ID
    // =====================================

    public UserProfile getUserById(int userID) {

        return getProfile(userID);
    }

    // =====================================
    // Map User To Safe DTO
    // =====================================

    private UserProfile mapToProfile(User user) {

        return new UserProfile(
                user.getUserID(),
                user.getRoleID(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.isActive(),
                user.getCreatedAt()
        );
    }

    // =====================================
    // Safe User Profile DTO
    // =====================================

    public static final class UserProfile {

        private final int userID;
        private final int roleID;
        private final String fullName;
        private final String email;
        private final String phone;
        private final boolean active;
        private final java.time.LocalDateTime createdAt;

        public UserProfile(
                int userID,
                int roleID,
                String fullName,
                String email,
                String phone,
                boolean active,
                java.time.LocalDateTime createdAt
        ) {
            this.userID = userID;
            this.roleID = roleID;
            this.fullName = fullName;
            this.email = email;
            this.phone = phone;
            this.active = active;
            this.createdAt = createdAt;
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

        public java.time.LocalDateTime getCreatedAt() {
            return createdAt;
        }
    }
}
package Service;

import dao.RoleDAO;
import dao.UserDAO;

import model.Role;
import model.User;

import org.mindrot.jbcrypt.BCrypt;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO;
    private final RoleDAO roleDAO;
    private final TransactionManager transactionManager;
    private final ValidationService validationService;

    private static final String DEFAULT_ROLE = "User";

    public AuthService(
            UserDAO userDAO,
            RoleDAO roleDAO,
            TransactionManager transactionManager,
            ValidationService validationService
    ) {
        this.userDAO = userDAO;
        this.roleDAO = roleDAO;
        this.transactionManager = transactionManager;
        this.validationService = validationService;
    }

    // =========================
    // Registration
    // =========================

    public AuthResult register(
            String fullName,
            String email,
            String phone,
            String password
    ) {

        validationService.validateRequired(fullName, "Full Name");
        validationService.validateEmail(email);
        validationService.validatePhoneOptional(phone);
        validationService.validatePassword(password);

        String normalizedEmail = normalizeEmail(email);

        validateBcryptPasswordLength(password);

        return transactionManager.execute(con -> {

            // Check whether email already exists
            if (userDAO.existsByEmail(con, normalizedEmail)) {
                throw new IllegalArgumentException(
                        "An account with this email already exists."
                );
            }

            // Always assign the default User role.
            Role userRole = roleDAO.findByName(con, DEFAULT_ROLE)
                    .orElseThrow(() -> new IllegalStateException(
                            "Default User role was not found in the database."
                    ));

            // Hash password before storing it
            String passwordHash = BCrypt.hashpw(
                    password,
                    BCrypt.gensalt(12)
            );

            User user = new User(
                    userRole.getRoleID(),
                    fullName.trim(),
                    normalizedEmail,
                    normalizePhone(phone),
                    passwordHash
            );

            // Insert user into SQL Server
            userDAO.insert(con, user);

            // Return safe user information
            return new AuthResult(
                    user.getUserID(),
                    user.getFullName(),
                    user.getEmail(),
                    userRole.getRoleName()
            );
        });
    }

    // =========================
    // Login
    // =========================

    public AuthResult login(String email, String password) {

        validationService.validateEmail(email);
        validationService.validateRequired(password, "Password");

        String normalizedEmail = normalizeEmail(email);

        return transactionManager.execute(con -> {

            Optional<User> optionalUser =
                    userDAO.findByEmail(con, normalizedEmail);

            // Generic message to avoid revealing whether an email exists
            if (optionalUser.isEmpty()) {
                throw new IllegalArgumentException(
                        "Invalid email or password."
                );
            }

            User user = optionalUser.get();

            // Reject inactive accounts
            if (!user.isActive()) {
                throw new IllegalArgumentException(
                        "Invalid email or password."
                );
            }

            // Verify password against stored BCrypt hash
            boolean passwordMatches;

            try {
                passwordMatches = BCrypt.checkpw(
                        password,
                        user.getPasswordHash()
                );
            } catch (IllegalArgumentException ex) {
                passwordMatches = false;
            }

            if (!passwordMatches) {
                throw new IllegalArgumentException(
                        "Invalid email or password."
                );
            }

            // Get user's role
            Role role = roleDAO.findById(con, user.getRoleID())
                    .orElseThrow(() -> new IllegalStateException(
                            "User role was not found."
                    ));

            return new AuthResult(
                    user.getUserID(),
                    user.getFullName(),
                    user.getEmail(),
                    role.getRoleName()
            );
        });
    }

    // =========================
    // Helper Methods
    // =========================

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizePhone(String phone) {
        if (phone == null || phone.isBlank()) {
            return null;
        }

        return phone.trim();
    }

    private void validateBcryptPasswordLength(String password) {

        int byteLength = password.getBytes(StandardCharsets.UTF_8).length;

        if (byteLength > 72) {
            throw new IllegalArgumentException(
                    "Password must not exceed 72 bytes."
            );
        }
    }

    // =========================
    // Safe Authentication Result
    // =========================

    public static final class AuthResult {

        private final int userID;
        private final String fullName;
        private final String email;
        private final String roleName;

        public AuthResult(
                int userID,
                String fullName,
                String email,
                String roleName
        ) {
            this.userID = userID;
            this.fullName = fullName;
            this.email = email;
            this.roleName = roleName;
        }

        public int getUserID() {
            return userID;
        }

        public String getFullName() {
            return fullName;
        }

        public String getEmail() {
            return email;
        }

        public String getRoleName() {
            return roleName;
        }
    }
}
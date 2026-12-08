package Service;

import dao.UserDAO;
import dao.RoleDAO;

import model.User;
import model.Role;

import org.mindrot.jbcrypt.BCrypt;

import java.util.Optional;

public class AdminInitializer {

    private static final String ADMIN_NAME = "Hossam";
    private static final String ADMIN_EMAIL = "Hossam1234@gmail.com";
    private static final String ADMIN_PASSWORD = "123456789123";

    private final TransactionManager tx;
    private final UserDAO userDAO;
    private final RoleDAO roleDAO;

    public AdminInitializer(
            TransactionManager tx,
            UserDAO userDAO,
            RoleDAO roleDAO
    ) {
        this.tx = tx;
        this.userDAO = userDAO;
        this.roleDAO = roleDAO;
    }

    public void initialize() {

        tx.run(con -> {

            // 1. Get Admin Role
            Role adminRole = roleDAO.findByName(con, "Admin")
                    .orElseThrow(() ->
                            new IllegalStateException(
                                    "Admin role does not exist in database."
                            )
                    );

            // 2. Check if Admin account already exists
            Optional<User> existingUser =
                    userDAO.findByEmail(con, ADMIN_EMAIL);

            if (existingUser.isPresent()) {

                User user = existingUser.get();

                if (user.getRoleID() != adminRole.getRoleID()) {

                    throw new IllegalStateException(
                            "This email already belongs to a non-admin account."
                    );
                }

                System.out.println("Admin account already exists.");

                return;
            }

            // 3. Generate BCrypt password hash
            String passwordHash = BCrypt.hashpw(
                    ADMIN_PASSWORD,
                    BCrypt.gensalt()
            );

            // 4. Create Admin User
            User admin = new User(
                    adminRole.getRoleID(),
                    ADMIN_NAME,
                    ADMIN_EMAIL,
                    null,
                    passwordHash
            );

            // 5. Save Admin in database
            userDAO.insert(con, admin);

            System.out.println("Admin account created successfully.");
            System.out.println("Admin Email: " + ADMIN_EMAIL);
        });
    }
}
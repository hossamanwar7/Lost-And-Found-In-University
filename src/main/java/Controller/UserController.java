
        package Controller;

import Service.UserService;
import Service.UserService.UserProfile;

public class UserController {

    private final UserService userService;

    // Constructor
    public UserController(UserService userService) {
        this.userService = userService;
    }


    // Get User Profile

    public UserProfile getProfile(int userID) {

        return userService.getProfile(userID);
    }

    // Update User Profile
    // =========================

    public UserProfile updateProfile(
            int userID,
            String fullName,
            String phone
    ) {

        return userService.updateProfile(
                userID,
                fullName,
                phone
        );
    }


    // Get User By ID
    // =========================

    public UserProfile getUserById(int userID) {

        return userService.getUserById(userID);
    }
}

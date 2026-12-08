
        package Controller;

import Service.AuthService;
import Service.AuthService.AuthResult;

public class AuthController {

    private final AuthService authService;

    // Constructor
    public AuthController(AuthService authService) {
        this.authService = authService;
    }


    // Registration

    public AuthResult register(
            String fullName,
            String email,
            String phone,
            String password
    ) {

        return authService.register(
                fullName,
                email,
                phone,
                password );
    }

     // Login

    public AuthResult login(
            String email,
            String password
    ) {

        return authService.login(
                email,
                password );
    }
}

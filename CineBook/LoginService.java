
public class LoginService {

    // Login method
    boolean login(String email, String password) {

        if (email.isEmpty() || password.isEmpty()) {

            System.out.println("Email and password cannot be empty!");

            return false;
        }

        System.out.println("Login successful!");

        return true;
    }
}

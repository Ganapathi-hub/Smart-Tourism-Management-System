
package Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;

import java.util.Scanner;
import java.security.SecureRandom;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.SecretKeyFactory;
import java.util.Base64;

import Model.User;

public class UserService {

    Scanner sc = new Scanner(System.in);

    private User loggedInUser;

    // Password hashing using PBKDF2
    private String hashPassword(String password) throws Exception {

        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, 65536, 256);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return Base64.getEncoder().encodeToString(salt)
                + ":" +
                Base64.getEncoder().encodeToString(hash);
    }

    // Verify password during login
    private boolean verifyPassword(String password, String storedHash)
            throws Exception {

        String[] parts = storedHash.split(":");

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] originalHash = Base64.getDecoder().decode(parts[1]);

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, 65536, 256);

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] newHash = factory.generateSecret(spec).getEncoded();

        spec.clearPassword();

        return java.security.MessageDigest.isEqual(
                originalHash, newHash);
    }

    // User Registration
    public void registerUser() {

        System.out.println("\n----- USER REGISTRATION -----");

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email address!");
            return;
        }

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        if (!isValidPassword(password)) {

            System.out.println("Invalid Password!");
            System.out.println("Password must contain:");
            System.out.println("- Minimum 8 characters");
            System.out.println("- At least one uppercase letter");
            System.out.println("- At least one lowercase letter");
            System.out.println("- At least one digit");
            System.out.println("- At least one special character (@#$%^&+=!)");

            return;
        }

        System.out.print("Enter Phone Number: ");
        String phoneNumber = sc.nextLine().trim();

        if (!isValidPhoneNumber(phoneNumber)) {
            System.out.println("Invalid phone number!");
            System.out.println("Phone number must contain exactly 10 digits.");
            System.out.println("It must start with 6, 7, 8, or 9.");
            return;
        }
        String sql = "INSERT INTO users "
                + "(user_name, email, password_hash, phone_number) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            String hashedPassword = hashPassword(password);

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, hashedPassword);
                ps.setString(4, phoneNumber);

                int rows = ps.executeUpdate();

                if (rows > 0) {

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            System.out.println(
                                    "Registration Successful!");
                            System.out.println(
                                    "Your User ID: " + rs.getInt(1));
                        }
                    }
                }
            }

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {
                System.out.println("Email already registered!");
            } else {
                e.printStackTrace();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // User Login

    // User Login
    public void loginUser() {

        System.out.println("\n----- USER LOGIN -----");

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();
        if (!isValidEmail(email)) {
            System.out.println("Invalid email address!");
            return;
        }

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql = "SELECT * FROM users WHERE email = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, email);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {

                        String storedHash =
                                rs.getString("password_hash");

                        if (verifyPassword(password, storedHash)) {

                            int id = rs.getInt("user_id");
                            String name = rs.getString("user_name");
                            String phone = rs.getString("phone_number");
                            String role = rs.getString("role");

                            loggedInUser = new User(
                                    id, name, email, password, phone, role);

                            System.out.println("Login Successful!");
                            System.out.println("Welcome " + name);
                            System.out.println("Your Role: " + role);

                            return;
                        }
                    }
                }
            }

            System.out.println("Invalid Email or Password!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Get currently logged-in user
    public User getLoggedInUser() {
        return loggedInUser;
    }
    
 // Logout
    public void logoutUser() {

        loggedInUser = null;

        System.out.println("Logout Successful!");
    }
    
 // Email Validation
    private boolean isValidEmail(String email) {

        String emailPattern =
                "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";

        return email != null && email.matches(emailPattern);
    }
    
 // Phone Number Validation
    private boolean isValidPhoneNumber(String phoneNumber) {

        String phonePattern = "^[6-9][0-9]{9}$";

        return phoneNumber != null && phoneNumber.matches(phonePattern);
    }
    
 // Password Validation
    private boolean isValidPassword(String password) {

        String passwordPattern =
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*[0-9])(?=.*[@#$%^&+=!]).{8,}$";

        return password != null && password.matches(passwordPattern);
    }
}


package Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import Service.DBConnection;

public class AdminService {

    public void viewAllUsers() {

        String sql = "SELECT user_id, user_name, email, phone_number, role FROM users";

        int count = 0;

        System.out.println("\n----- REGISTERED USERS -----");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    count++;

                    System.out.println("\nUser ID: " + rs.getInt("user_id"));
                    System.out.println("User Name: " + rs.getString("user_name"));
                    System.out.println("Email: " + rs.getString("email"));
                    System.out.println("Phone Number: " + rs.getString("phone_number"));
                    System.out.println("Role: " + rs.getString("role"));

                    System.out.println("----------------------------");
                }

                System.out.println("\nTotal Registered Users: " + count);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

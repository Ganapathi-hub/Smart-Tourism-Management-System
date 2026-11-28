
package Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Scanner;

import Service.DBConnection;

public class DestinationManagement {

    Scanner sc = new Scanner(System.in);

    // Add Destination
    public void addDestination() {

        System.out.println("\n----- ADD NEW DESTINATION -----");

        System.out.print("Enter Destination Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Location: ");
        String location = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Entry Fee: ");
        double entryFee = sc.nextDouble();
        sc.nextLine();

        String sql = "INSERT INTO destinations "
                   + "(destination_name, location, category, entry_fee) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, location);
                ps.setString(3, category);
                ps.setDouble(4, entryFee);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("\nDestination Added Successfully!");
                } else {
                    System.out.println("\nFailed to Add Destination!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    // View All Destinations
    public void viewAllDestinations() {

        String sql = "SELECT * FROM destinations";

        System.out.println("\n----- ALL TOURIST DESTINATIONS -----");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 java.sql.ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.println("\nDestination ID: "
                            + rs.getInt("destination_id"));

                    System.out.println("Destination Name: "
                            + rs.getString("destination_name"));

                    System.out.println("Location: "
                            + rs.getString("location"));

                    System.out.println("Category: "
                            + rs.getString("category"));

                    System.out.println("Entry Fee: "
                            + rs.getDouble("entry_fee"));

                    System.out.println("----------------------------");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    // Update Destination
    public void updateDestination() {

        System.out.println("\n----- UPDATE DESTINATION -----");

        System.out.print("Enter Destination ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Destination Name: ");
        String name = sc.nextLine();

        System.out.print("Enter New Location: ");
        String location = sc.nextLine();

        System.out.print("Enter New Category: ");
        String category = sc.nextLine();

        System.out.print("Enter New Entry Fee: ");
        double entryFee = sc.nextDouble();
        sc.nextLine();

        String sql = "UPDATE destinations SET destination_name = ?, "
                   + "location = ?, category = ?, entry_fee = ? "
                   + "WHERE destination_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, location);
                ps.setString(3, category);
                ps.setDouble(4, entryFee);
                ps.setInt(5, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("\nDestination Updated Successfully!");
                } else {
                    System.out.println("\nDestination ID Not Found!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    

    // Delete Destination
    public void deleteDestination() {

        System.out.println("\n----- DELETE DESTINATION -----");

        System.out.print("Enter Destination ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM destinations WHERE destination_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("\nDestination Deleted Successfully!");
                } else {
                    System.out.println("\nDestination ID Not Found!");
                }
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            System.out.println("\nCannot Delete This Destination!");
            System.out.println("It is linked to existing tour packages or bookings.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}


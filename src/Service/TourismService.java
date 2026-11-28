
package Service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

public class TourismService {

    Scanner sc = new Scanner(System.in);

    // Display destinations from MySQL
    public void displayDestinations() {

        System.out.println("\n----- TOURIST DESTINATIONS -----");

        String sql = "SELECT * FROM destinations";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery(sql)) {

                boolean found = false;

                while (rs.next()) {

                    System.out.println("\nDestination ID: "
                            + rs.getInt("destination_id"));

                    System.out.println("Name: "
                            + rs.getString("destination_name"));

                    System.out.println("Location: "
                            + rs.getString("location"));

                    System.out.println("Category: "
                            + rs.getString("category"));

                    System.out.println("Entry Fee: Rs."
                            + rs.getDouble("entry_fee"));

                    found = true;
                }

                if (!found) {
                    System.out.println("No destinations available!");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Smart Destination Recommendation from MySQL
    public void recommendDestinations() {

        System.out.println("\n----- SMART DESTINATION RECOMMENDATION -----");

        System.out.println("1. Nature");
        System.out.println("2. Historical");
        System.out.println("3. Heritage");
        System.out.println("4. Beach");

        System.out.print("Select your preference: ");
        int choice = sc.nextInt();

        String category = "";

        switch (choice) {

            case 1:
                category = "Nature";
                break;

            case 2:
                category = "Historical";
                break;

            case 3:
                category = "Heritage";
                break;

            case 4:
                category = "Beach";
                break;

            default:
                System.out.println("Invalid choice!");
                return;
        }

        String sql = "SELECT destination_name, location "
                   + "FROM destinations WHERE category = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, category);

                try (ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    System.out.println("\nRecommended Destinations:");

                    while (rs.next()) {

                        System.out.println(
                                rs.getString("destination_name")
                                + " - "
                                + rs.getString("location"));

                        found = true;
                    }

                    if (!found) {
                        System.out.println("No destinations available!");
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Display tour packages from MySQL

public void displayTourPackages() {

    System.out.println("\n----- AVAILABLE TOUR PACKAGES -----");
    
    System.out.println("\n----- STANDARD PACKAGE FACILITIES -----");
    System.out.println("1. Comfortable Hotel Accommodation");
    System.out.println("2. Daily Breakfast");
    System.out.println("3. Local Sightseeing");
    System.out.println("4. Transportation Facilities");
    System.out.println("5. Tour Guide Assistance");

    System.out.println("\n----- PREMIUM PACKAGE FACILITIES -----");
    System.out.println("1. 4-Star / 5-Star Hotel Accommodation");
    System.out.println("2. Breakfast, Lunch and Dinner");
    System.out.println("3. AC Private Transportation");
    System.out.println("4. All Major Sightseeing Locations");
    System.out.println("5. Professional Tour Guide");
    System.out.println("6. Special Travel Assistance");
    System.out.println("7. Welcome Drinks");

    String sql =
            "SELECT d.destination_name, p.package_id, "
            + "p.package_name, p.base_price "
            + "FROM tour_packages p "
            + "JOIN destinations d "
            + "ON p.destination_id = d.destination_id "
            + "ORDER BY d.destination_id, p.package_id";

    try (Connection con = DBConnection.getConnection()) {

        if (con == null) {
            return;
        }

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            String previousDestination = "";

            while (rs.next()) {

                String destination =
                        rs.getString("destination_name");

                if (!destination.equals(previousDestination)) {

                    System.out.println("\n===== "
                            + destination + " =====");

                    previousDestination = destination;
                }

                System.out.println(
                        "Package ID: " + rs.getInt("package_id"));

                System.out.println(
                        "Package: " + rs.getString("package_name"));

                System.out.println(
                        "Price Per Person: Rs."
                        + rs.getDouble("base_price"));

                System.out.println("-------------------------");
            }
        }

    } catch (Exception e) {
        e.printStackTrace();
    }
}

}

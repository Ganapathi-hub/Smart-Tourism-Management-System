
package Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

import Service.DBConnection;

public class AdminBookingService {


	// View All Bookings

	public void viewAllBookings() {

	    String sql = "SELECT b.booking_id, u.user_name, "
	               + "d.destination_name, p.package_name, "
	               + "b.number_of_people, b.total_amount, "
	               + "b.travel_date, b.booking_status "
	               + "FROM bookings b "
	               + "JOIN users u ON b.user_id = u.user_id "
	               + "JOIN destinations d ON b.destination_id = d.destination_id "
	               + "JOIN tour_packages p ON b.package_id = p.package_id";

	    int count = 0;

	    System.out.println("\n========== ALL BOOKINGS ==========");

	    try (Connection con = DBConnection.getConnection()) {

	        if (con == null) {
	            return;
	        }

	        try (PreparedStatement ps = con.prepareStatement(sql);
	             ResultSet rs = ps.executeQuery()) {

	            while (rs.next()) {

	                count++;

	                System.out.println("\nBooking ID: "
	                        + rs.getInt("booking_id"));

	                System.out.println("User Name: "
	                        + rs.getString("user_name"));

	                System.out.println("Destination: "
	                        + rs.getString("destination_name"));

	                System.out.println("Package: "
	                        + rs.getString("package_name"));

	                System.out.println("Number of People: "
	                        + rs.getInt("number_of_people"));

	                java.sql.Date travelDate = rs.getDate("travel_date");

	                System.out.println("Travel Date: "
	                        + (travelDate != null ? travelDate : "Not specified"));

	                System.out.println("Total Amount: "
	                        + rs.getDouble("total_amount"));

	                System.out.println("Booking Status: "
	                        + rs.getString("booking_status"));

	                System.out.println("----------------------------------");
	            }

	            System.out.println("\nTotal Bookings: " + count);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

    

    // Update Booking Status
	@SuppressWarnings("resource")
 public void updateBookingStatus() {

     Scanner sc = new Scanner(System.in);

     System.out.println("\n----- UPDATE BOOKING STATUS -----");
     System.out.print("Enter Booking ID: ");

     int bookingId = sc.nextInt();
     sc.nextLine();

     String currentStatus = null;

     try (Connection con = DBConnection.getConnection()) {

         if (con == null) {
             return;
         }

         // Check current booking status
         String checkSql =
                 "SELECT booking_status FROM bookings WHERE booking_id = ?";

         try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {

             checkPs.setInt(1, bookingId);

             try (ResultSet rs = checkPs.executeQuery()) {

                 if (rs.next()) {
                     currentStatus = rs.getString("booking_status");
                 } else {
                     System.out.println("\nBooking ID Not Found!");
                     return;
                 }
             }
         }

         // Prevent changes to cancelled bookings
         if ("CANCELLED".equalsIgnoreCase(currentStatus)) {
             System.out.println("\nThis booking is already CANCELLED.");
             System.out.println("Admin cannot change its status!");
             return;
         }

         int choice;

         // Show options based on current status
         if ("PENDING".equalsIgnoreCase(currentStatus)) {

             System.out.println("\n1. CONFIRMED");
             System.out.println("2. CANCELLED");

             System.out.print("Select New Status: ");
             choice = sc.nextInt();
             sc.nextLine();

             if (choice == 1) {
                 currentStatus = "CONFIRMED";
             } else if (choice == 2) {
                 currentStatus = "CANCELLED";
             } else {
                 System.out.println("Invalid Choice!");
                 return;
             }

         } else if ("CONFIRMED".equalsIgnoreCase(currentStatus)) {

             System.out.println("\n1. CANCELLED");

             System.out.print("Select New Status: ");
             choice = sc.nextInt();
             sc.nextLine();

             if (choice == 1) {
                 currentStatus = "CANCELLED";
             } else {
                 System.out.println("Invalid Choice!");
                 return;
             }

         } else {
             System.out.println("\nUnknown Booking Status!");
             return;
         }

         // Update booking status
         String updateSql =
                 "UPDATE bookings SET booking_status = ? "
               + "WHERE booking_id = ?";

         try (PreparedStatement ps = con.prepareStatement(updateSql)) {

             ps.setString(1, currentStatus);
             ps.setInt(2, bookingId);

             int rows = ps.executeUpdate();

             if (rows > 0) {
                 System.out.println("\nBooking Status Updated Successfully!");
                 System.out.println("New Status: " + currentStatus);
             } else {
                 System.out.println("\nUnable to update booking status!");
             }
         }

     } catch (Exception e) {
         e.printStackTrace();
     }
 }

    

    // Dashboard Statistics
    public void showDashboardStatistics() {

        String sql = "SELECT "
                   + "(SELECT COUNT(*) FROM users) AS total_users, "
                   + "(SELECT COUNT(*) FROM destinations) AS total_destinations, "
                   + "(SELECT COUNT(*) FROM tour_packages) AS total_packages, "
                   + "(SELECT COUNT(*) FROM bookings) AS total_bookings, "
                   + "(SELECT COUNT(*) FROM bookings WHERE booking_status = 'PENDING') AS pending_bookings, "
                   + "(SELECT COUNT(*) FROM bookings WHERE booking_status = 'CONFIRMED') AS confirmed_bookings, "
                   + "(SELECT COUNT(*) FROM bookings WHERE booking_status = 'CANCELLED') AS cancelled_bookings";

        System.out.println("\n========== DASHBOARD STATISTICS ==========");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\nTotal Registered Users: "
                            + rs.getInt("total_users"));

                    System.out.println("Total Destinations: "
                            + rs.getInt("total_destinations"));

                    System.out.println("Total Tour Packages: "
                            + rs.getInt("total_packages"));

                    System.out.println("Total Bookings: "
                            + rs.getInt("total_bookings"));

                    System.out.println("Pending Bookings: "
                            + rs.getInt("pending_bookings"));

                    System.out.println("Confirmed Bookings: "
                            + rs.getInt("confirmed_bookings"));

                    System.out.println("Cancelled Bookings: "
                            + rs.getInt("cancelled_bookings"));
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}


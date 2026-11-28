
package Service;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Scanner;

import Model.User;
import Model.Booking;

public class BookingService {

    private Scanner sc = new Scanner(System.in);
    

    // Book Tour
    public void bookTour(User user) {

        System.out.println("\n----- TOUR BOOKING -----");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            // Display available destinations
            String destinationSQL =
                    "SELECT destination_id, destination_name "
                    + "FROM destinations";

            System.out.println("\nAvailable Destinations:");

            try (PreparedStatement ps =
                    con.prepareStatement(destinationSQL);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.println(
                            rs.getInt("destination_id") + ". "
                            + rs.getString("destination_name"));
                }
            }

            // Select destination
            System.out.print("\nEnter Destination ID: ");
            int destinationId = sc.nextInt();
            sc.nextLine();

            String destinationName;

            String findDestination =
                    "SELECT destination_name FROM destinations "
                    + "WHERE destination_id = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(findDestination)) {

                ps.setInt(1, destinationId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Invalid Destination ID!");
                        return;
                    }

                    destinationName =
                            rs.getString("destination_name");
                }
            }

            // Display packages for selected destination
            String packageSQL =
                    "SELECT package_id, package_name, base_price "
                    + "FROM tour_packages "
                    + "WHERE destination_id = ?";

            System.out.println("\n----- AVAILABLE PACKAGES -----");
            
            
            System.out.println("Destination: " + destinationName);

            try (PreparedStatement ps =
                    con.prepareStatement(packageSQL)) {

                ps.setInt(1, destinationId);

                try (ResultSet rs = ps.executeQuery()) {

                    boolean found = false;

                    while (rs.next()) {

                        System.out.println("\nPackage ID: "
                                + rs.getInt("package_id"));

                        System.out.println("Package Name: "
                                + rs.getString("package_name"));

                        System.out.println("Price Per Person: Rs."
                                + rs.getDouble("base_price"));

                        found = true;
                    }

                    if (!found) {
                        System.out.println(
                                "No packages available for this destination!");
                        return;
                    }
                }
            }

            // Select package
            System.out.print("\nEnter Package ID: ");
            int packageId = sc.nextInt();
            sc.nextLine();

            String packageName;
            double price;

            // Verify package belongs to selected destination
            String selectedPackage =
                    "SELECT package_name, base_price "
                    + "FROM tour_packages "
                    + "WHERE package_id = ? AND destination_id = ?";

            try (PreparedStatement ps =
                    con.prepareStatement(selectedPackage)) {

                ps.setInt(1, packageId);
                ps.setInt(2, destinationId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println(
                                "Invalid Package ID for this destination!");
                        return;
                    }

                    packageName = rs.getString("package_name");
                    price = rs.getDouble("base_price");
                }
            }

            // Number of travellers
            System.out.print("Enter Number of Travellers: ");
            int people = sc.nextInt();
            sc.nextLine();

            if (people <= 0) {
                System.out.println(
                        "Invalid number of travellers!");
                return;
            }
            

         // Select Travel Date

         LocalDate travelDate;

         while (true) {

             System.out.print("Enter Travel Date (YYYY-MM-DD): ");

             String dateInput = sc.nextLine();

             try {

                 travelDate = LocalDate.parse(dateInput);

                 if (travelDate.isBefore(LocalDate.now())) {

                     System.out.println("Past dates are not allowed!");
                     continue;
                 }

                 break;

             } catch (DateTimeParseException e) {

                 System.out.println("Invalid date format!");
                 System.out.println("Please enter date in YYYY-MM-DD format.");
             }
         }


            // Automatic cost calculation
            double total = price * people;
            
         // Check Destination Daily Capacity

            String capacitySQL =
                    "SELECT d.daily_capacity, " +
                    "COALESCE(SUM(b.number_of_people), 0) AS booked_people " +
                    "FROM destinations d " +
                    "LEFT JOIN bookings b ON d.destination_id = b.destination_id " +
                    "AND b.travel_date = ? " +
                    "AND b.booking_status IN ('PENDING', 'CONFIRMED') " +
                    "WHERE d.destination_id = ? " +
                    "GROUP BY d.destination_id, d.daily_capacity";

            PreparedStatement capacityPS = con.prepareStatement(capacitySQL);

            capacityPS.setDate(1, java.sql.Date.valueOf(travelDate));
            capacityPS.setInt(2, destinationId);

            ResultSet capacityRS = capacityPS.executeQuery();

            if (capacityRS.next()) {

                int capacity = capacityRS.getInt("daily_capacity");
                int bookedPeople = capacityRS.getInt("booked_people");

                int availableCapacity = capacity - bookedPeople;

                System.out.println("Daily Capacity: " + capacity);
                System.out.println("Already Booked: " + bookedPeople);
                System.out.println("Available Seats: " + availableCapacity);

                if (people > availableCapacity) {
                    System.out.println("Sorry! Not enough capacity available for this date.");
                    capacityRS.close();
                    capacityPS.close();
                    return;
                }
            }

            capacityRS.close();
            capacityPS.close();

            System.out.println("\n----- BOOKING COST -----");

            System.out.println("Destination: " + destinationName);
            System.out.println("Package: " + packageName);
            System.out.println("Price Per Person: Rs." + price);
            System.out.println("Number of Travellers: " + people);
            System.out.println("Total Amount: Rs." + total);

            // Insert booking into database
            String insertSQL =
                    "INSERT INTO bookings "
                  + "(user_id, destination_id, package_id, "
                  + "number_of_people, total_amount, travel_date) "
                  + "VALUES (?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps =
                    con.prepareStatement(
                            insertSQL,
                            Statement.RETURN_GENERATED_KEYS)) {

            	ps.setInt(1, user.getUserId());
            	ps.setInt(2, destinationId);
            	ps.setInt(3, packageId);
            	ps.setInt(4, people);
            	ps.setDouble(5, total);
            	ps.setDate(6, java.sql.Date.valueOf(travelDate));

                ps.executeUpdate();

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {

                        int bookingId = rs.getInt(1);

                        Booking booking = new Booking(
                                bookingId,
                                user.getUserId(),
                                user.getUserName(),
                                destinationName,
                                packageName,
                                people,
                                total,
                                travelDate,
                                "PENDING"
                        );

                        System.out.println("\nBooking Successful!");

                        booking.displayBooking();
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


 // View My Bookings

 public void viewBookings(User user) {

     System.out.println("\n----- MY BOOKINGS -----");

     String sql =
             "SELECT b.booking_id, b.user_id, u.user_name, "
             + "d.destination_name, p.package_name, "
             + "b.number_of_people, b.total_amount, "
             + "b.travel_date, b.booking_status "
             + "FROM bookings b "
             + "JOIN users u ON b.user_id = u.user_id "
             + "JOIN destinations d "
             + "ON b.destination_id = d.destination_id "
             + "JOIN tour_packages p "
             + "ON b.package_id = p.package_id "
             + "WHERE b.user_id = ?";

     boolean found = false;

     try (Connection con = DBConnection.getConnection()) {

         if (con == null) {
             return;
         }

         try (PreparedStatement ps = con.prepareStatement(sql)) {

             ps.setInt(1, user.getUserId());

             try (ResultSet rs = ps.executeQuery()) {

                 while (rs.next()) {

                     java.sql.Date sqlDate = rs.getDate("travel_date");

                     LocalDate travelDate = (sqlDate != null)
                             ? sqlDate.toLocalDate()
                             : null;

                     Booking booking = new Booking(
                             rs.getInt("booking_id"),
                             rs.getInt("user_id"),
                             rs.getString("user_name"),
                             rs.getString("destination_name"),
                             rs.getString("package_name"),
                             rs.getInt("number_of_people"),
                             rs.getDouble("total_amount"),
                             travelDate,
                             rs.getString("booking_status")
                     );

                     booking.displayBooking();

                     found = true;
                 }
             }
         }

         if (!found) {
             System.out.println("No bookings found for "
                     + user.getUserName());
         }

     } catch (Exception e) {
         e.printStackTrace();
     }
 }


 // Cancel Booking

 public void cancelBooking(User user) {

     System.out.println("\n----- BOOKING CANCELLATION -----");
     System.out.print("Enter Booking ID: ");

     int id = sc.nextInt();
     sc.nextLine();

     String checkSql =
             "SELECT booking_status FROM bookings "
           + "WHERE booking_id = ? AND user_id = ?";

     String updateSql =
             "UPDATE bookings SET booking_status = 'CANCELLED' "
           + "WHERE booking_id = ? AND user_id = ? "
           + "AND booking_status IN ('PENDING', 'CONFIRMED')";

     try (Connection con = DBConnection.getConnection()) {

         if (con == null) {
             return;
         }

         // Check whether the booking belongs to the logged-in user
         try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {

             checkPs.setInt(1, id);
             checkPs.setInt(2, user.getUserId());

             try (ResultSet rs = checkPs.executeQuery()) {

                 if (rs.next()) {

                     String status = rs.getString("booking_status");

                     if ("CANCELLED".equalsIgnoreCase(status)) {
                         System.out.println("This booking is already cancelled!");
                         return;
                     }

                 } else {
                     System.out.println(
                             "Invalid Booking ID or booking does not belong to you!");
                     return;
                 }
             }
         }

         // Update booking status
         try (PreparedStatement updatePs = con.prepareStatement(updateSql)) {

             updatePs.setInt(1, id);
             updatePs.setInt(2, user.getUserId());

             int rows = updatePs.executeUpdate();

             if (rows > 0) {
                 System.out.println("Booking cancelled successfully!");
             } else {
                 System.out.println("Unable to cancel this booking.");
             }
         }

     } catch (Exception e) {
         e.printStackTrace();
     }
 }

}

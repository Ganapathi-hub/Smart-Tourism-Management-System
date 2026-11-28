
package Model;

import java.time.LocalDate;

public class Booking {

    private int bookingId;
    private int userId;
    private String userName;
    private String destinationName;
    private String packageName;
    private int numberOfPeople;
    private double totalAmount;
    private LocalDate travelDate;
    private String bookingStatus;

    // Constructor
    public Booking(int bookingId, int userId, String userName,
            String destinationName, String packageName,
            int numberOfPeople, double totalAmount,
            LocalDate travelDate, String bookingStatus) {

        this.bookingId = bookingId;
        this.userId = userId;
        this.userName = userName;
        this.destinationName = destinationName;
        this.packageName = packageName;
        this.numberOfPeople = numberOfPeople;
        this.totalAmount = totalAmount;
        this.travelDate = travelDate;
        this.bookingStatus = bookingStatus;
    }

    public int getBookingId() {
        return bookingId;
    }

    public int getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public String getPackageName() {
        return packageName;
    }

    public int getNumberOfPeople() {
        return numberOfPeople;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public LocalDate getTravelDate() {
        return travelDate;
    }

    public String getBookingStatus() {
        return bookingStatus;
    }

    // Display booking details
    public void displayBooking() {

        System.out.println("\n----- BOOKING DETAILS -----");

        System.out.println("Booking ID: " + bookingId);
        System.out.println("User ID: " + userId);
        System.out.println("User Name: " + userName);
        System.out.println("Destination: " + destinationName);
        System.out.println("Package: " + packageName);
        System.out.println("Travellers: " + numberOfPeople);
        System.out.println("Travel Date: " +
                (travelDate != null ? travelDate : "Not specified"));
        System.out.println("Total Amount: Rs." + totalAmount);
        System.out.println("Booking Status: " + bookingStatus);
    }
}

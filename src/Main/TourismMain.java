
package Main;

import java.util.Scanner;

import Service.UserService;
import Service.TourismService;
import Service.BookingService;
import Model.User;
import Admin.AdminService;
import Admin.DestinationManagement;
import Admin.PackageManagement;
import Admin.AdminBookingService;

public class TourismMain {

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        UserService userService = new UserService();

        TourismService tourismService = new TourismService();

        BookingService bookingService = new BookingService();
        AdminService adminService = new AdminService();
        DestinationManagement destinationManagement = new DestinationManagement();
        PackageManagement packageManagement = new PackageManagement();
        AdminBookingService adminBookingService = new AdminBookingService();

        int choice=0;

        do {

            System.out.println("\n================================");
            System.out.println("  SMART TOURISM MANAGEMENT");
            System.out.println("================================");

            System.out.println("1. User Registration");
            System.out.println("2. Login");
            System.out.println("3. Exit");

            System.out.print("Enter Your Choice: ");

            if (!sc.hasNextInt()) {
                System.out.println("Invalid choice! Please enter 1, 2 or 3.");
                sc.nextLine();
                continue;
            }

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

                case 1:
                    userService.registerUser();
                    break;

                case 2:

                    userService.loginUser();

                    User user = userService.getLoggedInUser();

                    if (user != null) {

                        if (user.getRole().equals("ADMIN")) {

                        	adminMenu(userService, 
                        			adminService,
                        			destinationManagement,
                        			packageManagement,
                        			adminBookingService);

                        } else {

                            userMenu(userService,
                                    tourismService,
                                    bookingService);
                        }
                    }

                    break;

                case 3:
                    System.out.println(
                            "Thank you for using Smart Tourism!");
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

        } while (choice != 3);
    }

    // USER DASHBOARD
    public static void userMenu(UserService userService,
            TourismService tourismService,
            BookingService bookingService) {

        int choice;

        do {

            System.out.println("\n================================");
            System.out.println("       USER DASHBOARD");
            System.out.println("================================");

            System.out.println("1. View Tourist Destinations");
            System.out.println("2. View Tour Packages");
            System.out.println("3. Book a Tour");
            System.out.println("4. Smart Destination Recommendation");
            System.out.println("5. View My Bookings");
            System.out.println("6. Cancel Booking");
            System.out.println("7. Logout");

            System.out.print("\nEnter Your Choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            User user = userService.getLoggedInUser();

            switch (choice) {

                case 1:
                    tourismService.displayDestinations();
                    break;

                case 2:
                    tourismService.displayTourPackages();
                    break;

                case 3:
                    bookingService.bookTour(user);
                    break;

                case 4:
                    tourismService.recommendDestinations();
                    break;

                case 5:
                    bookingService.viewBookings(user);
                    break;

                case 6:
                    bookingService.cancelBooking(user);
                    break;

                case 7:
                    userService.logoutUser();
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

            if (choice != 7) {
                pressEnter();
                clearScreen();
            }

        } while (choice != 7);
    }

    // ADMIN DASHBOARD
    public static void adminMenu(UserService userService, AdminService adminService,
    		DestinationManagement destinationManagement,
    		PackageManagement packageManagement,
    		AdminBookingService adminBookingService){

        int choice;

        do {

            System.out.println("\n================================");
            System.out.println("       ADMIN DASHBOARD");
            System.out.println("================================");

            System.out.println("1. View All Users");
            System.out.println("2. Manage Destinations");
            System.out.println("3. Manage Tour Packages");
            System.out.println("4. View All Bookings");
            System.out.println("5. Update Booking Status");
            System.out.println("6. Dashboard Statistics");
            System.out.println("7. Logout");

            System.out.print("\nEnter Your Choice: ");

            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {

            	case 1:
            		adminService.viewAllUsers();
            		pressEnter();
            		break;

            	case 2:
            	    destinationMenu(destinationManagement);
            	    break;

            	case 3:
            	    packageMenu(packageManagement);
            	    break;

            	case 4:
            	    adminBookingService.viewAllBookings();
            	    pressEnter();
            	    break;

            	case 5:
            	    adminBookingService.updateBookingStatus();
            	    pressEnter();
            	    break;

            	case 6:
            	    adminBookingService.showDashboardStatistics();
            	    pressEnter();
            	    break;

                case 7:
                    userService.logoutUser();
                    break;

                default:
                    System.out.println("Invalid Choice!");
            }

            if (choice != 7) {
                pressEnter();
                clearScreen();
            }

        } while (choice != 7);
    }
    

public static void destinationMenu(DestinationManagement destinationManagement) {

    int choice;

    do {
        System.out.println("\n================================");
        System.out.println("    DESTINATION MANAGEMENT");
        System.out.println("================================");
        System.out.println("1. Add Destination");
        System.out.println("2. View All Destinations");
        System.out.println("3. Update Destination");
        System.out.println("4. Delete Destination");
        System.out.println("5. Back to Admin Dashboard");

        System.out.print("\nEnter Your Choice: ");
        choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {

            case 1:
                destinationManagement.addDestination();
                pressEnter();
                break;

            case 2:
                destinationManagement.viewAllDestinations();
                pressEnter();
                break;

            case 3:
                destinationManagement.updateDestination();
                pressEnter();
                break;

            case 4:
                destinationManagement.deleteDestination();
                pressEnter();
                break;

            case 5:
                System.out.println("Returning to Admin Dashboard...");
                break;

            default:
                System.out.println("Invalid Choice!");
        }

    } while (choice != 5);
}


public static void packageMenu(PackageManagement packageManagement) {

    int choice;

    do {
        System.out.println("\n================================");
        System.out.println("       PACKAGE MANAGEMENT");
        System.out.println("================================");
        System.out.println("1. Add Tour Package");
        System.out.println("2. View All Tour Packages");
        System.out.println("3. Update Tour Package");
        System.out.println("4. Delete Tour Package");
        System.out.println("5. Back to Admin Dashboard");

        System.out.print("\nEnter Your Choice: ");
        choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {

            case 1:
                packageManagement.addPackage();
                pressEnter();
                break;

            case 2:
                packageManagement.viewAllPackages();
                pressEnter();
                break;

            case 3:
                packageManagement.updatePackage();
                pressEnter();
                break;

            case 4:
                packageManagement.deletePackage();
                pressEnter();
                break;

            case 5:
                System.out.println("Returning to Admin Dashboard...");
                break;

            default:
                System.out.println("Invalid Choice!");
        }

    } while (choice != 5);
}


    public static void pressEnter() {

        System.out.println(
                "\nPress Enter to continue...");

        sc.nextLine();
    }

    public static void clearScreen() {

        for (int i = 0; i < 30; i++) {
            System.out.println();
        }
    }
    
}

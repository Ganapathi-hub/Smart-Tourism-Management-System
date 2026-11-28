
package Admin;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

import Service.DBConnection;

public class PackageManagement {

    Scanner sc = new Scanner(System.in);


 // Add Tour Package

 public void addPackage() {

     System.out.println("\n----- ADD NEW TOUR PACKAGE -----");

     System.out.println("\nSelect Package Type:");
     System.out.println("1. Standard Package");
     System.out.println("2. Premium Package");
     System.out.print("Enter Choice: ");

     int packageChoice = sc.nextInt();
     sc.nextLine();

     String packageName;

     switch (packageChoice) {

         case 1:
             packageName = "Standard Package";
             break;

         case 2:
             packageName = "Premium Package";
             break;

         default:
             System.out.println("Invalid Package Choice!");
             return;
     }

     System.out.print("Enter Base Price: ");
     double basePrice = sc.nextDouble();

     System.out.print("Enter Destination ID: ");
     int destinationId = sc.nextInt();
     sc.nextLine();

     try (Connection con = DBConnection.getConnection()) {

         if (con == null) {
             return;
         }

         // Check whether destination exists
         String destinationSql =
                 "SELECT destination_id FROM destinations WHERE destination_id = ?";

         try (PreparedStatement ps = con.prepareStatement(destinationSql)) {

             ps.setInt(1, destinationId);

             try (ResultSet rs = ps.executeQuery()) {

                 if (!rs.next()) {
                     System.out.println("\nInvalid Destination ID!");
                     return;
                 }
             }
         }

         // Check duplicate package
         String checkSql =
                 "SELECT package_id FROM tour_packages "
               + "WHERE LOWER(TRIM(package_name)) = LOWER(TRIM(?)) "
               + "AND destination_id = ?";

         try (PreparedStatement ps = con.prepareStatement(checkSql)) {

             ps.setString(1, packageName);
             ps.setInt(2, destinationId);

             try (ResultSet rs = ps.executeQuery()) {

                 if (rs.next()) {
                     System.out.println("\nThis package already exists for this destination!");
                     System.out.println("Please use Update Package or Delete Package.");
                     return;
                 }
             }
         }

         // Insert new package
         String sql =
                 "INSERT INTO tour_packages "
               + "(package_name, base_price, destination_id) "
               + "VALUES (?, ?, ?)";

         try (PreparedStatement ps = con.prepareStatement(sql)) {

             ps.setString(1, packageName);
             ps.setDouble(2, basePrice);
             ps.setInt(3, destinationId);

             int rows = ps.executeUpdate();

             if (rows > 0) {
                 System.out.println("\nTour Package Added Successfully!");
             } else {
                 System.out.println("\nFailed to Add Tour Package!");
             }
         }

     } catch (Exception e) {
         e.printStackTrace();
     }
 }


    // View All Tour Packages
    public void viewAllPackages() {

        String sql = "SELECT p.package_id, p.package_name, "
                   + "p.base_price, d.destination_name "
                   + "FROM tour_packages p "
                   + "LEFT JOIN destinations d "
                   + "ON p.destination_id = d.destination_id";

        System.out.println("\n----- ALL TOUR PACKAGES -----");

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    System.out.println("\nPackage ID: "
                            + rs.getInt("package_id"));

                    System.out.println("Package Name: "
                            + rs.getString("package_name"));

                    System.out.println("Base Price: "
                            + rs.getDouble("base_price"));

                    System.out.println("Destination: "
                            + rs.getString("destination_name"));

                    System.out.println("----------------------------");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    


 // Update Tour Package

 public void updatePackage() {

     System.out.println("\n----- UPDATE TOUR PACKAGE -----");

     System.out.print("Enter Package ID: ");
     int id = sc.nextInt();
     sc.nextLine();

     try (Connection con = DBConnection.getConnection()) {

         if (con == null) {
             return;
         }

         // Check whether package exists
         String checkSql =
                 "SELECT package_name FROM tour_packages WHERE package_id = ?";

         try (PreparedStatement checkPs = con.prepareStatement(checkSql)) {

             checkPs.setInt(1, id);

             try (ResultSet rs = checkPs.executeQuery()) {

                 if (rs.next()) {

                     String packageName = rs.getString("package_name");

                     System.out.println("\nPackage Name: " + packageName);

                 } else {

                     System.out.println("\nPackage ID Not Found!");
                     return;
                 }
             }
         }

         // Enter new price
         System.out.print("Enter New Base Price: ");
         double price = sc.nextDouble();
         sc.nextLine();

         if (price <= 0) {
             System.out.println("\nPrice must be greater than zero!");
             return;
         }

         // Update only base price
         String sql =
                 "UPDATE tour_packages SET base_price = ? "
               + "WHERE package_id = ?";

         try (PreparedStatement ps = con.prepareStatement(sql)) {

             ps.setDouble(1, price);
             ps.setInt(2, id);

             int rows = ps.executeUpdate();

             if (rows > 0) {
                 System.out.println("\nTour Package Updated Successfully!");
             } else {
                 System.out.println("\nFailed to Update Package!");
             }
         }

     } catch (Exception e) {
         e.printStackTrace();
     }
 }


    // Delete Tour Package
    public void deletePackage() {

        System.out.println("\n----- DELETE TOUR PACKAGE -----");

        System.out.print("Enter Package ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM tour_packages WHERE package_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            if (con == null) {
                return;
            }

            try (PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, id);

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    System.out.println("\nTour Package Deleted Successfully!");
                } else {
                    System.out.println("\nPackage ID Not Found!");
                }
            }

        } catch (java.sql.SQLIntegrityConstraintViolationException e) {
            System.out.println("\nCannot Delete This Tour Package!");
            System.out.println("This package is linked to existing bookings.");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}

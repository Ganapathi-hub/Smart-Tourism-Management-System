
package Model;

public abstract class TourPackage {

    protected int packageId;
    protected String packageName;
    protected double basePrice;

    // Constructor
    public TourPackage(int packageId, String packageName,
                       double basePrice) {

        this.packageId = packageId;
        this.packageName = packageName;
        this.basePrice = basePrice;
    }
    
    public String getPackageName() {
        return packageName;
    }

    // Abstract method
    public abstract double calculatePrice();

    // Display package details
    public void displayPackage() {

        System.out.println("Package ID: " + packageId);
        System.out.println("Package Name: " + packageName);
        System.out.println("Base Price: Rs." + basePrice);
        System.out.println("Total Price: Rs." + calculatePrice());
    }
    
}


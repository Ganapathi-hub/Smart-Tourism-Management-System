
package Model;

public class PremiumPackage extends TourPackage {

    public PremiumPackage(int packageId, String packageName,
                          double basePrice) {

        super(packageId, packageName, basePrice);
    }

    @Override
    public double calculatePrice() {

        return basePrice + 3000;
    }
}

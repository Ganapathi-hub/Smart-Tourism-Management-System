
package Model;

public class StandardPackage extends TourPackage {

    public StandardPackage(int packageId, String packageName,
                           double basePrice) {

        super(packageId, packageName, basePrice);
    }

    @Override
    public double calculatePrice() {

        return basePrice;
    }
}


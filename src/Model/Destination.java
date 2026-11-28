
package Model;

public class Destination {

    private int destinationId;
    private String destinationName;
    private String location;
    private String category;
    private double entryFee;

    // Constructor
    public Destination(int destinationId, String destinationName,
            String location, String category, double entryFee) {

        this.destinationId = destinationId;
        this.destinationName = destinationName;
        this.location = location;
        this.category = category;
        this.entryFee = entryFee;
    }

    // Getters
    public int getDestinationId() {
        return destinationId;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public String getLocation() {
        return location;
    }

    public String getCategory() {
        return category;
    }

    public double getEntryFee() {
        return entryFee;
    }

}


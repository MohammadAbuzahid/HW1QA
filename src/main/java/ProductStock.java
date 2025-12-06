package main.java;

public class ProductStock {

    private final String productId;
    private int availableQuantity;
    private int reservedQuantity;
    private int reorderThreshold;
    private int maxCapacity;

    public ProductStock(String productId, int initialStock, int reorderThreshold, int maxCapacity) {

        if (productId == null || productId.isEmpty())
            throw new IllegalArgumentException("Invalid productId");

        if (initialStock < 0)
            throw new IllegalArgumentException("Initial stock cannot be negative");

        if (reorderThreshold < 0)
            throw new IllegalArgumentException("Reorder threshold cannot be negative");

        if (maxCapacity < initialStock)
            throw new IllegalArgumentException("Max capacity cannot be less than initial stock");

        this.productId = productId;
        this.availableQuantity = initialStock;
        this.reorderThreshold = reorderThreshold;
        this.maxCapacity = maxCapacity;
        this.reservedQuantity = 0;
    }

    public String getProductId() {
        return productId;
    }
    
    public int getAvailableQuantity() {
        return availableQuantity;
    }

    public int getReservedQuantity() {
        return reservedQuantity;
    }

    public int getReorderThreshold() {
        return reorderThreshold;
    }

    public int getMaxCapacity() {
        return maxCapacity;
    }

    public void addStock(int quantity) {
        if (quantity < 0)
            throw new IllegalArgumentException("Invalid quantity");
        if (availableQuantity + quantity > maxCapacity)
            throw new IllegalArgumentException("Exceeds capacity");

        availableQuantity += quantity;
    }

    public void reserve(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Invalid quantity");
        if (quantity > availableQuantity)
            throw new IllegalArgumentException("Not enough stock");

        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void releaseReservation(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Invalid quantity");
        if (quantity > reservedQuantity)
            throw new IllegalArgumentException("Not enough reserved stock");

        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    public void shipReserved(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Invalid quantity");
        if (quantity > reservedQuantity)
            throw new IllegalArgumentException("Not enough reserved stock");

        reservedQuantity -= quantity;
        // shipped → لا يعود لمخزون available
    }

    public void removeDamaged(int quantity) {
        if (quantity <= 0)
            throw new IllegalArgumentException("Invalid quantity");
        if (quantity > availableQuantity)
            throw new IllegalArgumentException("Exceeds available quantity");

        availableQuantity -= quantity;
    }

    public boolean isReorderNeeded() {
        return availableQuantity <= reorderThreshold;
    }

    public void updateReorderThreshold(int newThreshold) {
        if (newThreshold < 0 || newThreshold > maxCapacity)
            throw new IllegalArgumentException("Invalid threshold");

        this.reorderThreshold = newThreshold;
    }

    public void updateMaxCapacity(int newCapacity) {
        if (newCapacity < availableQuantity || newCapacity < reorderThreshold)
            throw new IllegalArgumentException("Invalid capacity");

        this.maxCapacity = newCapacity;
    }
}

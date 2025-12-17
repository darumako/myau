package com.autopartsstore.model;

import java.math.BigDecimal;

public class Part {
    private int partId;
    private String sku;
    private String name;
    private String description;
    private int categoryId;
    private int supplierId;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private int quantityInStock;
    private int minStockLevel;
    private String locationInStore;

    // Конструкторы
    public Part() {}

    public Part(String sku, String name, String description, int categoryId,
                int supplierId, BigDecimal purchasePrice, BigDecimal sellingPrice,
                int quantityInStock, int minStockLevel, String locationInStore) {
        this.sku = sku;
        this.name = name;
        this.description = description;
        this.categoryId = categoryId;
        this.supplierId = supplierId;
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantityInStock = quantityInStock;
        this.minStockLevel = minStockLevel;
        this.locationInStore = locationInStore;
    }

    // Геттеры и сеттеры
    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public BigDecimal getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(BigDecimal sellingPrice) { this.sellingPrice = sellingPrice; }

    public int getQuantityInStock() { return quantityInStock; }
    public void setQuantityInStock(int quantityInStock) { this.quantityInStock = quantityInStock; }

    public int getMinStockLevel() { return minStockLevel; }
    public void setMinStockLevel(int minStockLevel) { this.minStockLevel = minStockLevel; }

    public String getLocationInStore() { return locationInStore; }
    public void setLocationInStore(String locationInStore) { this.locationInStore = locationInStore; }

    @Override
    public String toString() {
        return name + " (" + sku + ") - " + sellingPrice + " руб.";
    }
}
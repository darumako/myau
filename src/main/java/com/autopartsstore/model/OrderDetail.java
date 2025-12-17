package com.autopartsstore.model;

import java.math.BigDecimal;

public class OrderDetail {
    private int orderDetailId;
    private int orderId;
    private int partId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;

    // Для отображения в GUI
    private String partName;
    private String partSku;

    // Конструкторы
    public OrderDetail() {
        this.quantity = 1;
        this.unitPrice = BigDecimal.ZERO;
        this.subtotal = BigDecimal.ZERO;
    }

    public OrderDetail(int orderId, int partId, int quantity, BigDecimal unitPrice) {
        this();
        this.orderId = orderId;
        this.partId = partId;
        this.quantity = quantity;
        this.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        calculateSubtotal();
    }

    // Геттеры и сеттеры
    public int getOrderDetailId() { return orderDetailId; }
    public void setOrderDetailId(int orderDetailId) { this.orderDetailId = orderDetailId; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public int getPartId() { return partId; }
    public void setPartId(int partId) { this.partId = partId; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        calculateSubtotal();
    }

    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice != null ? unitPrice : BigDecimal.ZERO;
        calculateSubtotal();
    }

    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal != null ? subtotal : BigDecimal.ZERO;
    }

    public String getPartName() { return partName; }
    public void setPartName(String partName) { this.partName = partName; }

    public String getPartSku() { return partSku; }
    public void setPartSku(String partSku) { this.partSku = partSku; }

    /**
     * Рассчитать итоговую сумму
     */
    private void calculateSubtotal() {
        if (unitPrice != null && quantity > 0) {
            subtotal = unitPrice.multiply(new BigDecimal(quantity));
        } else {
            subtotal = BigDecimal.ZERO;
        }
    }

    /**
     * Увеличить количество
     */
    public void increaseQuantity() {
        quantity++;
        calculateSubtotal();
    }

    /**
     * Уменьшить количество
     */
    public void decreaseQuantity() {
        if (quantity > 1) {
            quantity--;
            calculateSubtotal();
        }
    }

    @Override
    public String toString() {
        return String.format("%s (x%d) = %.2f руб.",
                partName != null ? partName : "Запчасть #" + partId,
                quantity, subtotal);
    }
}
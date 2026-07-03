package com.demo.order;

public class CreateOrderResponse {
    private Long orderId;
    private String shippingAddress;
    private String zipCode;
    private String status;

    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}

package com.demo.order;

public class CreateOrderRequest {
    private Long userId;
    private String productId;
    private int quantity;
    // D20: 新增必填字段 payChannel（接口兼容缺陷）
    // private String payChannel;

    public CreateOrderRequest() {}
    public CreateOrderRequest(Long userId, String productId, int quantity) {
        this.userId = userId; this.productId = productId; this.quantity = quantity;
    }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

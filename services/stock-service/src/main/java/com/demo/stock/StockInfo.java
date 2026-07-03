package com.demo.stock;

public class StockInfo {
    private String productId;
    private int quantity;
    // D18: quantity long→double 引入精度问题（接口兼容缺陷）
    // D19: 新增 available 字段未通知消费者

    public StockInfo() {}
    public StockInfo(String productId, int quantity) {
        this.productId = productId; this.quantity = quantity;
    }
    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}

package com.demo.stock;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    // D26: 超卖——缺少乐观锁 @Version
    // D23: 成功响应码 200 → 204 No Content（接口兼容缺陷）
    // D25: 删除 PUT 接口，仅保留 PATCH

    @PostMapping("/deduct")
    public String deduct(@RequestBody DeductRequest req) {
        // 简化的扣库存逻辑——生产代码应加 @Transactional + 乐观锁
        int newQuantity = getCurrentStock(req.getProductId()) - req.getQuantity();
        if (newQuantity < 0) {
            return "INSUFFICIENT_STOCK";
        }
        // save to DB...
        return "OK";
    }

    @GetMapping("/{productId}")
    public StockInfo query(@PathVariable String productId) {
        return new StockInfo(productId, getCurrentStock(productId));
    }

    private int getCurrentStock(String productId) {
        return 100; // stub
    }
}

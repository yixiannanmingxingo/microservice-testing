package com.demo.order;

import com.demo.user.User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class OrderService {

    private final RestTemplate restTemplate;

    public OrderService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public CreateOrderResponse createOrder(CreateOrderRequest req) {
        // 1. 查用户地址——对 user-service 的强依赖
        //    B1/B2/B3 变更后此处 throw NullPointerException / DeserializationException
        User user = restTemplate.getForObject(
            "http://localhost:8081/api/users/" + req.getUserId(),
            User.class);

        String shippingAddr = user.getAddress();
        String zip = user.getZipCode();

        // 2. 扣减库存
        restTemplate.postForObject(
            "http://localhost:8083/api/stock/deduct",
            new DeductRequest(req.getProductId(), req.getQuantity()),
            Void.class);

        // D26: 超卖——扣库存方法缺少乐观锁 @Version
        // D06: PENDING→PAID 缺少幂等校验

        // 3. 生成订单
        CreateOrderResponse resp = new CreateOrderResponse();
        resp.setOrderId(System.currentTimeMillis());
        resp.setShippingAddress(shippingAddr);
        resp.setZipCode(zip);
        resp.setStatus("CREATED");
        return resp;
    }
}

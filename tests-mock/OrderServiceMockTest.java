import com.demo.order.CreateOrderRequest;
import com.demo.order.CreateOrderResponse;
import com.demo.order.OrderService;
import com.demo.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Mock 隔离测试 — 方案A
 *
 * 注意：此测试中 Mock 数据在编写时写死为基线版本（B0）的 API 响应结构，
 * 不会随 user-service 的演化而更新。当提供者侧 API 发生字段级语义变更时，
 * Mock 仍返回旧的响应结构，测试呈现"假阴性"——测试通过但生产环境真实调用失败。
 */
public class OrderServiceMockTest {

    private RestTemplate mockRest;
    private OrderService orderService;

    @BeforeEach
    public void setUp() {
        mockRest = mock(RestTemplate.class);
        orderService = new OrderService(mockRest);
    }

    @Test
    public void testCreateOrder_mockUserService_B0_baseline() {
        // === 构造 Mock 数据 —— 硬编码为 B0 版本的接口形态 ===
        User mockUser = new User();
        mockUser.setUserId(1001L);
        mockUser.setName("测试用户");
        mockUser.setAddress("北京市海淀区");   // ← B1/B2 变更后此字段不再存在
        mockUser.setZipCode("100080");        // ← B3 变更后此类型变化
        mockUser.setPhone("13800138000");

        when(mockRest.getForObject(
            contains("/api/users/1001"), eq(User.class)))
            .thenReturn(mockUser);

        when(mockRest.postForObject(anyString(), any(), eq(Void.class)))
            .thenReturn(null);

        // === 执行测试 ===
        CreateOrderResponse resp = orderService.createOrder(
            new CreateOrderRequest(1001L, "P001", 2));

        // === 断言 ===
        assertNotNull(resp.getOrderId());
        assertEquals("北京市海淀区", resp.getShippingAddress());
        assertEquals("100080", resp.getZipCode());

        // ⚠ 危险：在 B1（address 删除）注入后
        // mockUser 依然返回含 address 的对象，断言依然通过
        // 但生产环境中真实的 user-service 返回的 JSON 已不含 address 字段
        // order-service 的 RestTemplate 反序列化会抛出 NullPointerException
        // → 这就是"假阴性"：测试绿灯，生产崩溃
    }

    @Test
    public void testCreateOrder_quantityMustBePositive() {
        // 边界条件：数量为 0 应拒绝
        // D35 种子缺陷
        assertThrows(IllegalArgumentException.class, () -> {
            orderService.createOrder(new CreateOrderRequest(1001L, "P001", 0));
        });
    }
}

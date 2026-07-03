import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import com.demo.user.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.DefaultUriBuilderFactory;

import static org.junit.jupiter.api.Assertions.*;

/**
 * CDC 契约测试（消费者端）— 方案B
 *
 * order-service 作为消费者，声明它对 user-service API 的期望（契约）。
 * 该契约被发布到 Pact Broker，user-service 在其 CI 流水线中拉取并验证。
 * 一旦 user-service 的 API 发生破坏性变更，契约校验立即失败，
 * 在 PR/CI 阶段即被拦截。
 */
@ExtendWith(PactConsumerTestExt.class)
public class OrderServicePactTest {

    @Pact(consumer = "order-service", provider = "user-service")
    public V4Pact getUserPact(PactDslWithProvider builder) {
        return builder
            .given("用户 1001 存在于数据库中")
            .uponReceiving("查询用户 1001 的请求")
                .path("/api/users/1001")
                .method("GET")
            .willRespondWith()
                .status(200)
                .headers("Content-Type", "application/json")
                .body(new PactDslJsonBody()
                    .integerType("userId", 1001)
                    .stringType("name", "张三")
                    .stringType("address", "北京市海淀区")
                    .stringType("zipCode", "100080")
                    .stringType("phone", "13800138000"))
            .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "getUserPact")
    public void testOrderServiceConsumesUserApi(MockServer mockServer) {
        RestTemplate rt = new RestTemplate();
        rt.setUriTemplateHandler(new DefaultUriBuilderFactory(mockServer.getUrl()));

        // 通过 Pact Mock Server 调用——而非 Mockito
        // Pact 会在提供者端用相同的契约校验真实的 API 响应
        User user = rt.getForObject("/api/users/1001", User.class);

        assertNotNull(user);
        assertEquals(1001L, user.getUserId());
        assertEquals("张三", user.getName());
        assertEquals("北京市海淀区", user.getAddress());
        assertEquals("100080", user.getZipCode());

        // 当 user-service 的 API 发生变更（如删除 address 字段），
        // 提供者端 Pact 验证会失败：真实响应不再包含契约中声明的 address 字段
        // → CI 阻断，缺陷无法进入生产环境
    }
}

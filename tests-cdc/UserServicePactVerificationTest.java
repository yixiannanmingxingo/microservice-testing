import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactBroker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;

/**
 * CDC 契约测试（提供者端）— 方案B
 *
 * user-service 作为提供者，从 Pact Broker 拉取所有消费者的契约，
 * 在本地启动真实服务，逐一验证真实 API 响应是否满足契约要求。
 */
@Provider("user-service")
@PactBroker(url = "http://localhost:9292")  // Pact Broker 地址
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class UserServicePactVerificationTest {

    @LocalServerPort
    private int port;

    @BeforeEach
    public void setUp(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget("localhost", port));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    public void verifyPact(PactVerificationContext context) {
        // 验证前准备：根据 Pact 中的 given 条件准备测试数据
        context.verifyInteraction();
    }

    @State("用户 1001 存在于数据库中")
    public void user1001Exists() {
        // 插入测试数据到数据库
        // INSERT INTO user_table VALUES (1001, '张三', '北京市海淀区', '100080', ...);
    }

    // 此验证在 CI 流水线中自动运行：
    // 1. mvn test → 启动 user-service
    // 2. 从 Pact Broker 拉取 order-service 的契约
    // 3. 对每个契约路径发起 HTTP 请求
    // 4. 校验响应 JSON 是否与契约声明一致
    // 5. 如 B1（address 删除）后，真实响应不含 address → 校验失败 → CI 阻断
}

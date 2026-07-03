package com.demo.user;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    // B9: URL路径变更 — 将 "/api/users" 改为 "/api/v2/users"

    @GetMapping("/{id}")
    public User getUser(@PathVariable Long id) {
        // B7: 状态码变更 — 返回 ResponseEntity.status(201).body(...)
        // B8: Content-Type变更 — produces = "application/vnd.api+json"

        return new User(
            id,
            "张三",
            "北京市海淀区",
            "100080",
            "13800138000"
        );
    }
}

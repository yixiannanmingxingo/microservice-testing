package com.demo.user;

import javax.persistence.Entity;
import javax.persistence.Id;

@Entity
public class User {

    @Id
    private Long userId;

    private String name;

    // B1: 字段删除 — 注释此行即注入缺陷
    // B2: 字段重命名 — 将 address 改为 shippingAddr
    private String address;

    // B3: 类型变更 — 将 String 改为 Integer
    private String zipCode;

    private String phone;

    // B4: 必填字段新增 — 取消注释并加 @javax.validation.constraints.NotNull
    // @javax.validation.constraints.NotNull
    // private String email;

    public User() {}

    public User(Long userId, String name, String address, String zipCode, String phone) {
        this.userId = userId;
        this.name = name;
        this.address = address;
        this.zipCode = zipCode;
        this.phone = phone;
    }

    // getters & setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getZipCode() { return zipCode; }
    public void setZipCode(String zipCode) { this.zipCode = zipCode; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
}

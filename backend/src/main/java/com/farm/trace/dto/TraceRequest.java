package com.farm.trace.dto;

import jakarta.validation.constraints.NotBlank;

public class TraceRequest {
    @NotBlank(message = "产品ID不能为空")
    private String productId;
    private String productName;
    private String category;
    private String origin;
    @NotBlank(message = "操作类型不能为空")
    private String action;
    private String data;

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getData() { return data; }
    public void setData(String data) { this.data = data; }
}

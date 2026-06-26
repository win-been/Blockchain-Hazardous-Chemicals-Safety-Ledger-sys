package com.farm.trace.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.farm.trace.dto.ApiResponse;
import com.farm.trace.dto.TraceRequest;
import com.farm.trace.entity.FarmProduct;
import com.farm.trace.entity.TraceRecord;
import com.farm.trace.mapper.FarmProductMapper;
import com.farm.trace.mapper.TraceRecordMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class TraceService {

    private static final Logger log = LoggerFactory.getLogger(TraceService.class);

    @Autowired
    private FarmProductMapper productMapper;

    @Autowired
    private TraceRecordMapper traceRecordMapper;

    @Autowired
    private WeBaseService weBaseService;

    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> createProduct(TraceRequest request, String username, String role) {
        if (!"farmer".equals(role)) {
            return ApiResponse.error(403, "只有农户可以创建产品批次");
        }

        FarmProduct existing = productMapper.selectOne(
                new QueryWrapper<FarmProduct>().eq("product_id", request.getProductId())
        );
        if (existing != null) {
            return ApiResponse.error(400, "产品批次ID已存在");
        }

        List<Object> params = new ArrayList<>();
        params.add(request.getProductId());
        params.add(request.getProductName());
        params.add(request.getCategory());
        params.add(request.getOrigin());
        params.add(username);

        String txHash;
        try {
            String result = weBaseService.sendTransaction("createProduct", params);
            txHash = parseTxHash(result);
        } catch (IllegalStateException e) {
            log.warn("产品创建上链失败: {}", e.getMessage());
            return ApiResponse.error(502, e.getMessage());
        }

        FarmProduct product = new FarmProduct();
        product.setProductId(request.getProductId());
        product.setProductName(request.getProductName());
        product.setCategory(request.getCategory());
        product.setOrigin(request.getOrigin());
        product.setFarmerId(username);
        product.setStatus(0);
        product.setTxHash(txHash);
        productMapper.insert(product);

        TraceRecord record = new TraceRecord();
        record.setProductId(request.getProductId());
        record.setOperator(username);
        record.setRole(role);
        record.setAction("创建产品批次");
        record.setData(request.getData());
        record.setTxHash(txHash);
        traceRecordMapper.insert(record);

        Map<String, Object> data = new HashMap<>();
        data.put("txHash", txHash);
        data.put("productId", request.getProductId());
        return ApiResponse.success("产品创建成功，已上链", data);
    }

    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<?> addTraceInfo(TraceRequest request, String username, String role) {
        FarmProduct product = productMapper.selectOne(
                new QueryWrapper<FarmProduct>().eq("product_id", request.getProductId())
        );
        if (product == null) {
            return ApiResponse.error(404, "产品不存在");
        }

        int newStatus = getStatusByRole(role, request.getAction());
        if (newStatus < 0) {
            return ApiResponse.error(403, "无权限执行此操作");
        }

        int currentStatus = product.getStatus() == null ? 0 : product.getStatus();
        if (currentStatus >= 6) {
            return ApiResponse.error(400, "该产品已完成全部溯源流程，无需继续上链");
        }
        if (newStatus != currentStatus + 1) {
            return ApiResponse.error(400, "当前产品状态不允许此操作，下一步应执行：" + getNextStepLabel(currentStatus));
        }

        List<Object> params = new ArrayList<>();
        params.add(request.getProductId());
        params.add(username);
        params.add(role);
        params.add(request.getAction());
        params.add(request.getData() != null ? request.getData() : "");
        params.add(newStatus);

        String txHash;
        try {
            String result = weBaseService.sendTransaction("addTraceInfo", params);
            txHash = parseTxHash(result);
        } catch (IllegalStateException e) {
            log.warn("溯源信息上链失败: {}", e.getMessage());
            return ApiResponse.error(502, e.getMessage());
        }

        product.setStatus(newStatus);
        product.setTxHash(txHash);
        productMapper.update(product, new QueryWrapper<FarmProduct>().eq("product_id", request.getProductId()));

        TraceRecord record = new TraceRecord();
        record.setProductId(request.getProductId());
        record.setOperator(username);
        record.setRole(role);
        record.setAction(request.getAction());
        record.setData(request.getData());
        record.setTxHash(txHash);
        traceRecordMapper.insert(record);

        Map<String, Object> data = new HashMap<>();
        data.put("txHash", txHash);
        data.put("productId", request.getProductId());
        data.put("action", request.getAction());
        return ApiResponse.success("溯源信息上链成功", data);
    }

    public ApiResponse<?> queryTrace(String productId) {
        FarmProduct product = productMapper.selectOne(
                new QueryWrapper<FarmProduct>().eq("product_id", productId)
        );
        if (product == null) {
            return ApiResponse.error(404, "产品不存在");
        }

        List<TraceRecord> records = traceRecordMapper.selectList(
                new QueryWrapper<TraceRecord>().eq("product_id", productId).orderByAsc("create_time")
        );

        Map<String, Object> data = new HashMap<>();
        data.put("product", product);
        data.put("records", records);
        data.put("totalSteps", records.size());
        return ApiResponse.success(data);
    }

    public ApiResponse<?> getProductList(String keyword, Integer status) {
        QueryWrapper<FarmProduct> wrapper = new QueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like("product_id", keyword).or().like("product_name", keyword));
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        wrapper.orderByDesc("create_time");

        List<FarmProduct> products = productMapper.selectList(wrapper);

        Map<String, Object> data = new HashMap<>();
        data.put("list", products);
        data.put("total", products.size());
        return ApiResponse.success(data);
    }

    public ApiResponse<?> getStats() {
        long productCount = productMapper.selectCount(null);
        long traceCount = traceRecordMapper.selectCount(null);
        Map<String, Object> data = new HashMap<>();
        data.put("productCount", productCount);
        data.put("traceCount", traceCount);
        data.put("chainConnected", false);
        try {
            String chainProductCount = weBaseService.queryChain("getProductCount", Collections.emptyList());
            data.put("chainProductCount", parseFirstLong(chainProductCount));
            data.put("blockCount", parsePlainLong(weBaseService.queryBlockNumber()));
            data.put("chainConnected", true);
        } catch (Exception e) {
            log.warn("链上统计读取失败: {}", e.getMessage());
            data.put("chainProductCount", null);
            data.put("blockCount", null);
        }
        return ApiResponse.success(data);
    }

    private int getStatusByRole(String role, String action) {
        switch (role) {
            case "farmer":
                if ("种植信息".equals(action)) {
                    return 1;
                }
                if ("采摘信息".equals(action)) {
                    return 2;
                }
                return -1;
            case "processor":
                return "加工信息".equals(action) ? 3 : -1;
            case "regulator":
                return "质检信息".equals(action) ? 4 : -1;
            case "logistics":
                return "物流信息".equals(action) ? 5 : -1;
            case "seller":
                return "销售信息".equals(action) ? 6 : -1;
            default: return -1;
        }
    }

    private String getNextStepLabel(int currentStatus) {
        switch (currentStatus + 1) {
            case 1: return "农户录入种植信息";
            case 2: return "农户录入采摘信息";
            case 3: return "加工企业录入加工信息";
            case 4: return "监管方录入质检信息";
            case 5: return "物流企业录入物流信息";
            case 6: return "销售商录入销售信息";
            default: return "流程已完成";
        }
    }

    private String parseTxHash(String result) {
        if (result == null || result.isBlank()) {
            throw new IllegalStateException("WeBASE未返回交易结果，请检查节点、群组和合约配置");
        }
        try {
            JSONObject json = JSON.parseObject(result);
            if (json.containsKey("code") && json.getIntValue("code") != 200) {
                String message = json.getString("errorMessage");
                throw new IllegalStateException(message != null ? "WeBASE交易失败：" + message : "WeBASE交易失败");
            }
            if (json.containsKey("transactionHash")) {
                String txHash = json.getString("transactionHash");
                if (txHash != null && !txHash.isBlank()) {
                    return txHash;
                }
            }
            throw new IllegalStateException("WeBASE响应中没有交易哈希，请检查合约调用是否成功");
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            log.error("解析交易哈希失败", e);
            throw new IllegalStateException("解析WeBASE交易结果失败：" + e.getMessage(), e);
        }
    }

    private Long parseFirstLong(String result) {
        if (result == null || result.isBlank()) {
            return null;
        }
        try {
            String text = result.trim();
            if (text.startsWith("{")) {
                JSONObject json = JSON.parseObject(text);
                if (json.containsKey("code") && json.getIntValue("code") != 200) {
                    throw new IllegalStateException(json.getString("errorMessage"));
                }
                return null;
            }
            if (text.startsWith("[")) {
                Object value = JSON.parseArray(text).get(0);
                return value == null ? null : Long.parseLong(String.valueOf(value));
            }
            return Long.parseLong(text.replace("\"", ""));
        } catch (Exception e) {
            log.warn("解析链上计数失败: {}", result);
            return null;
        }
    }

    private Long parsePlainLong(String result) {
        if (result == null || result.isBlank()) {
            return null;
        }
        try {
            return Long.parseLong(result.trim());
        } catch (NumberFormatException e) {
            log.warn("解析区块高度失败: {}", result);
            return null;
        }
    }
}

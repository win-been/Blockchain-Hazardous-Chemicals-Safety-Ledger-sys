package com.farm.trace.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WeBaseService {

    private static final Logger log = LoggerFactory.getLogger(WeBaseService.class);

    @Value("${webase.front-url}")
    private String frontUrl;

    @Value("${webase.group-id}")
    private String groupId;

    @Value("${webase.user-address}")
    private String userAddress;

    @Value("${webase.contract-name}")
    private String contractName;

    @Value("${webase.contract-address}")
    private String contractAddress;

    public String sendTransaction(String funcName, List<Object> funcParam) {
        try {
            String url = buildFrontUrl("/WeBASE-Front/trans/handle");

            JSONObject body = new JSONObject();
            body.put("groupId", groupId);
            body.put("user", userAddress);
            body.put("contractName", contractName);
            body.put("contractPath", "/");
            body.put("version", "");
            body.put("contractAddress", contractAddress);
            body.put("funcName", funcName);
            body.put("funcParam", funcParam);
            body.put("contractAbi", getContractAbi());
            body.put("useAes", false);
            body.put("useCns", false);
            body.put("cnsName", "");

            log.info("WeBase请求: funcName={}, params={}", funcName, funcParam);

            String result = doPost(url, body.toJSONString());
            log.info("WeBase响应: {}", result);
            return result;
        } catch (Exception e) {
            log.error("调用WeBase失败: {}", e.getMessage(), e);
            throw new IllegalStateException("调用WeBASE失败：" + e.getMessage(), e);
        }
    }

    public String queryChain(String funcName, List<Object> funcParam) {
        try {
            String url = buildFrontUrl("/WeBASE-Front/trans/handle");

            JSONObject body = new JSONObject();
            body.put("groupId", groupId);
            body.put("user", userAddress);
            body.put("contractName", contractName);
            body.put("contractPath", "/");
            body.put("version", "");
            body.put("contractAddress", contractAddress);
            body.put("funcName", funcName);
            body.put("funcParam", funcParam);
            body.put("contractAbi", getContractAbi());
            body.put("useAes", false);
            body.put("useCns", false);
            body.put("cnsName", "");

            String result = doPost(url, body.toJSONString());
            log.info("WeBase查询响应: {}", result);
            return result;
        } catch (Exception e) {
            log.error("查询WeBase失败: {}", e.getMessage(), e);
            throw new IllegalStateException("查询WeBASE失败：" + e.getMessage(), e);
        }
    }

    public String queryBlockNumber() {
        try {
            String url = buildFrontUrl("/WeBASE-Front/" + groupId + "/web3/blockNumber");
            String result = doGet(url);
            log.info("WeBase区块高度响应: {}", result);
            return result;
        } catch (Exception e) {
            log.error("查询WeBase区块高度失败: {}", e.getMessage(), e);
            throw new IllegalStateException("查询WeBASE区块高度失败：" + e.getMessage(), e);
        }
    }

    private String doPost(String url, String jsonBody) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpPost httpPost = new HttpPost(url);
            httpPost.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));

            return httpClient.execute(httpPost, response -> {
                return EntityUtils.toString(response.getEntity());
            });
        }
    }

    private String buildFrontUrl(String path) {
        return frontUrl.replaceAll("/+$", "") + path;
    }

    private String doGet(String url) throws Exception {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet httpGet = new HttpGet(url);
            return httpClient.execute(httpGet, response -> EntityUtils.toString(response.getEntity()));
        }
    }

    private List<Object> getContractAbi() {
        String abiJson = """
                [{"constant":true,"inputs":[{"name":"_productId","type":"string"}],"name":"getTraceRecords","outputs":[{"name":"operators","type":"string[]"},{"name":"roles","type":"string[]"},{"name":"actions","type":"string[]"},{"name":"datas","type":"string[]"},{"name":"timestamps","type":"uint256[]"}],"payable":false,"stateMutability":"view","type":"function"},{"constant":true,"inputs":[],"name":"getProductCount","outputs":[{"name":"","type":"uint256"}],"payable":false,"stateMutability":"view","type":"function"},{"constant":false,"inputs":[{"name":"_productId","type":"string"},{"name":"_productName","type":"string"},{"name":"_category","type":"string"},{"name":"_origin","type":"string"},{"name":"_farmerId","type":"string"}],"name":"createProduct","outputs":[],"payable":false,"stateMutability":"nonpayable","type":"function"},{"constant":true,"inputs":[{"name":"_index","type":"uint256"}],"name":"getProductIdByIndex","outputs":[{"name":"","type":"string"}],"payable":false,"stateMutability":"view","type":"function"},{"constant":true,"inputs":[{"name":"_productId","type":"string"}],"name":"getProduct","outputs":[{"name":"productId","type":"string"},{"name":"productName","type":"string"},{"name":"category","type":"string"},{"name":"origin","type":"string"},{"name":"farmerId","type":"string"},{"name":"createTime","type":"uint256"},{"name":"status","type":"uint8"}],"payable":false,"stateMutability":"view","type":"function"},{"constant":true,"inputs":[{"name":"_productId","type":"string"}],"name":"getTraceCount","outputs":[{"name":"","type":"uint256"}],"payable":false,"stateMutability":"view","type":"function"},{"constant":false,"inputs":[{"name":"_productId","type":"string"},{"name":"_operator","type":"string"},{"name":"_role","type":"string"},{"name":"_action","type":"string"},{"name":"_data","type":"string"},{"name":"_newStatus","type":"uint8"}],"name":"addTraceInfo","outputs":[],"payable":false,"stateMutability":"nonpayable","type":"function"},{"anonymous":false,"inputs":[{"indexed":false,"name":"productId","type":"string"},{"indexed":false,"name":"productName","type":"string"},{"indexed":false,"name":"farmerId","type":"string"},{"indexed":false,"name":"timestamp","type":"uint256"}],"name":"ProductCreated","type":"event"},{"anonymous":false,"inputs":[{"indexed":false,"name":"productId","type":"string"},{"indexed":false,"name":"role","type":"string"},{"indexed":false,"name":"action","type":"string"},{"indexed":false,"name":"timestamp","type":"uint256"}],"name":"TraceAdded","type":"event"}]
                """;
        return JSON.parseArray(abiJson);
    }
}

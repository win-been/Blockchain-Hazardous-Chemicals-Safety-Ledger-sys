package com.farm.trace.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.farm.trace.dto.ApiResponse;
import com.farm.trace.dto.LoginRequest;
import com.farm.trace.entity.User;
import com.farm.trace.mapper.UserMapper;
import com.farm.trace.util.JwtUtil;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtUtil jwtUtil;

    public ApiResponse<?> login(LoginRequest request) {
        User user = userMapper.selectOne(
                new QueryWrapper<User>().eq("username", request.getUsername())
        );

        if (user == null) {
            return ApiResponse.error(401, "用户不存在");
        }

        String md5Password = DigestUtils.md5Hex(request.getPassword());
        if (!md5Password.equals(user.getPassword())) {
            return ApiResponse.error(401, "密码错误");
        }

        if (user.getStatus() == 0) {
            return ApiResponse.error(403, "账号已被禁用");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole());

        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("role", user.getRole());
        data.put("company", user.getCompany());

        return ApiResponse.success("登录成功", data);
    }
}

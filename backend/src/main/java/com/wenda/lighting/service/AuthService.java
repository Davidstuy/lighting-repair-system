package com.wenda.lighting.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.LineCaptcha;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.common.PasswordUtil;
import com.wenda.lighting.dto.LoginDto;
import com.wenda.lighting.dto.RegisterDto;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Duration CAPTCHA_TTL = Duration.ofMinutes(2);

    private final UserMapper userMapper;
    private final StringRedisTemplate redis;

    public Map<String, String> generateCaptcha() {
        LineCaptcha captcha = CaptchaUtil.createLineCaptcha(120, 40, 4, 20);
        String id = UUID.randomUUID().toString().replace("-", "");
        redis.opsForValue().set("captcha:" + id, captcha.getCode(), CAPTCHA_TTL);
        Map<String, String> result = new HashMap<>();
        result.put("captchaId", id);
        result.put("imageBase64", captcha.getImageBase64Data());
        return result;
    }

    public Map<String, Object> login(LoginDto dto) {
        verifyCaptcha(dto.getCaptchaId(), dto.getCaptchaCode());
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, dto.getPhone()));
        if (user == null || !PasswordUtil.hash(dto.getPassword(), dto.getPhone()).equals(user.getPassword())) {
            throw new BizException(1002, "手机号或密码错误");
        }
        if (user.getStatus() != 1) {
            throw new BizException(1003, "账号已被禁用");
        }
        StpUtil.login(user.getId());
        StpUtil.getSession().set("role", user.getRole());
        Map<String, Object> result = new HashMap<>();
        result.put("token", StpUtil.getTokenValue());
        result.put("role", user.getRole());
        result.put("name", user.getName());
        result.put("userId", user.getId());
        return result;
    }

    public Long register(RegisterDto dto) {
        verifyCaptcha(dto.getCaptchaId(), dto.getCaptchaCode());
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getPhone, dto.getPhone()));
        if (exists > 0) {
            throw new BizException(1004, "手机号已注册");
        }
        User user = new User();
        user.setPhone(dto.getPhone());
        user.setPassword(PasswordUtil.hash(dto.getPassword(), dto.getPhone()));
        user.setName(dto.getName());
        user.setRole(User.ROLE_CUSTOMER);
        user.setStatus(1);
        userMapper.insert(user);
        return user.getId();
    }

    private void verifyCaptcha(String id, String code) {
        String key = "captcha:" + id;
        String expected = redis.opsForValue().get(key);
        if (expected == null) {
            throw new BizException(1005, "验证码已过期，请刷新");
        }
        redis.delete(key);
        if (!expected.equalsIgnoreCase(code)) {
            throw new BizException(1006, "验证码错误");
        }
    }
}

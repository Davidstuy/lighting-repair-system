package com.wenda.lighting.service;

import com.wenda.lighting.common.BizException;
import com.wenda.lighting.common.PasswordUtil;
import com.wenda.lighting.dto.PasswordDto;
import com.wenda.lighting.dto.ProfileDto;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserMapper userMapper;

    public Map<String, Object> me(Long userId) {
        User u = requireUser(userId);
        Map<String, Object> item = new HashMap<>();
        item.put("userId", u.getId());
        item.put("name", u.getName());
        item.put("phone", u.getPhone());
        item.put("avatar", u.getAvatar());
        item.put("role", u.getRole());
        item.put("createTime", u.getCreateTime());
        return item;
    }

    @Transactional
    public void update(Long userId, ProfileDto dto) {
        User u = requireUser(userId);
        u.setName(dto.getName());
        u.setAvatar(dto.getAvatar());
        userMapper.updateById(u);
    }

    @Transactional
    public void changePassword(Long userId, PasswordDto dto) {
        User u = requireUser(userId);
        String oldHash = PasswordUtil.hash(dto.getOldPassword(), u.getPhone());
        if (!oldHash.equals(u.getPassword())) {
            throw new BizException(2048, "原密码不正确");
        }
        u.setPassword(PasswordUtil.hash(dto.getNewPassword(), u.getPhone()));
        userMapper.updateById(u);
    }

    private User requireUser(Long userId) {
        User u = userMapper.selectById(userId);
        if (u == null) {
            throw new BizException(2049, "用户不存在");
        }
        return u;
    }
}
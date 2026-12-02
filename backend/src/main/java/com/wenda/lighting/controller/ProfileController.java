package com.wenda.lighting.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.stp.StpUtil;
import com.wenda.lighting.common.Result;
import com.wenda.lighting.dto.PasswordDto;
import com.wenda.lighting.dto.ProfileDto;
import com.wenda.lighting.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Tag(name = "个人信息")
@RestController
@RequestMapping("/api/profile")
@SaCheckLogin
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    @Operation(summary = "我的个人信息")
    @GetMapping
    public Result<Map<String, Object>> me() {
        return Result.ok(profileService.me(StpUtil.getLoginIdAsLong()));
    }

    @Operation(summary = "修改昵称/头像")
    @PutMapping
    public Result<Void> update(@Valid @RequestBody ProfileDto dto) {
        profileService.update(StpUtil.getLoginIdAsLong(), dto);
        return Result.ok();
    }

    @Operation(summary = "修改密码")
    @PostMapping("/password")
    public Result<Void> changePassword(@Valid @RequestBody PasswordDto dto) {
        profileService.changePassword(StpUtil.getLoginIdAsLong(), dto);
        return Result.ok();
    }
}
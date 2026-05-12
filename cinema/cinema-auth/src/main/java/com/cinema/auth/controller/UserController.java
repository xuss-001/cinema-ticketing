package com.cinema.auth.controller;

import com.cinema.auth.config.CosConfig;
import com.cinema.auth.entity.User;
import com.cinema.auth.services.UserService;
import com.cinema.auth.util.CosUtil;
import com.cinema.auth.util.UserContextUtil;
import com.cinema.common.entity.BaseResponse;
import com.cinema.common.entity.ResultCode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping({"/auth/user"})
@Slf4j
public class UserController {
    @Autowired
    private UserService userService;
    @Autowired
    private UserContextUtil userContextUtil;
    @Autowired
    private CosUtil cosUtilAuth;
    @Autowired
    private CosConfig cosConfig;
    @Autowired
    private ObjectMapper objectMapper;

    @GetMapping({"/info"})
    @PreAuthorize("hasAuthority('admin')")
    public BaseResponse getUserInfo(@RequestParam("username") String username) {
        return this.userService.getUserInfo(username);
    }


    @GetMapping("/current")
    public BaseResponse getCurrentUserInfo() {
        String username = userContextUtil.getUsername();
        return this.userService.getUserInfo(username);
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('admin')")
   public BaseResponse getUserList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize) {
        return userService.getUserList(pageNum, pageSize);
    }

    @GetMapping("/list/filtered")
    @PreAuthorize("hasAuthority('admin')")
   public BaseResponse getFilteredUserList(
            @RequestParam(value = "pageNum", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "nickname", required = false) String nickname,
            @RequestParam(value = "status", required = false) Integer status,
            @RequestParam(value = "role", required = false) Integer role) {
        return userService.getFilteredUserList(pageNum, pageSize, nickname, status, role);
    }

    @PostMapping({"/admin/changeState"})
    @PreAuthorize("hasAuthority('admin')")
    public BaseResponse changeState(@RequestParam("username") String username, @RequestParam("state") Integer state) {
        return this.userService.changeState(username, state);
    }

    @PostMapping("/admin/create")
    @PreAuthorize("hasAuthority('admin')")
    public BaseResponse createUserByAdmin(
            @RequestPart("user") String userJson,
            @RequestPart(value = "avatarFile", required = false) MultipartFile avatarFile) {
        try {
            User user = objectMapper.readValue(userJson, User.class);

            if (user.getPhone() == null || user.getPassword() == null) {
                return BaseResponse.error(ResultCode.PARAM_ERROR);
            }

            User existingUser = userService.findByPhone(user.getPhone());
            if (existingUser != null) {
                return BaseResponse.error(400, "该手机号已注册");
            }

            if (user.getUsername() == null) {
                user.setUsername(user.getPhone());
            }

            String avatarUrl;
            if (avatarFile != null && !avatarFile.isEmpty()) {
                avatarUrl = cosUtilAuth.uploadFile(avatarFile, "user/avatar");
            } else {
                avatarUrl = cosConfig.getDefaultAvatarUrl();
            }
            user.setAvatar(avatarUrl);

            if (user.getStatus() == null) user.setStatus(1);

            return userService.createUserByAdmin(user);

        } catch (Exception e) {
            log.error("管理员创建用户失败", e);
            if (e instanceof org.springframework.dao.DuplicateKeyException) {
                return BaseResponse.error(400, "该手机号已注册");
            }
            return BaseResponse.error(ResultCode.USER_REGISTER_FAILED);
        }
    }
}

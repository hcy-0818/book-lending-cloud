package com.booklend.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.dto.LoginDTO;
import com.booklend.common.dto.UserDTO;
import com.booklend.common.entity.User;
import com.booklend.common.exception.BizException;
import com.booklend.common.result.R;
import com.booklend.common.utils.JwtUtil;
import com.booklend.user.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody @Valid LoginDTO loginDTO) {
        Map<String, Object> result = userService.login(loginDTO);
        return R.ok("登录成功", result);
    }

    /**
     * 微信一键登录（首次登录自动注册用户）
     */
    @PostMapping("/wx-login")
    public R<Map<String, Object>> wxLogin(@RequestBody Map<String, String> params) {
        String openid = params.get("openid");
        if (openid == null || openid.isBlank()) {
            return R.fail("openid不能为空");
        }
        Map<String, Object> result = userService.wxLogin(openid);
        return R.ok(result);
    }

    /**
     * 修改个人信息（需登录，从Header获取X-User-Id）
     */
    @PutMapping("/info")
    public R<Void> updateInfo(@RequestHeader("X-User-Id") Long userId,
                              @RequestBody @Valid UserDTO userDTO) {
        userDTO.setId(userId);
        userService.updateInfo(userDTO);
        return R.ok();
    }

    /**
     * 获取个人信息（从Header获取X-User-Id）
     */
    @GetMapping("/info")
    public R<User> getInfo(@RequestHeader("X-User-Id") Long userId) {
        User user = userService.getInfo(userId);
        return R.ok(user);
    }

    /**
     * 管理员查看用户列表
     */
    @GetMapping("/list")
    public R<Page<User>> list(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              HttpServletRequest request) {
        validateAdminToken(request);
        Page<User> page = userService.list(pageNum, pageSize);
        return R.ok(page);
    }

    /**
     * 管理员删除用户
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@PathVariable Long id,
                              HttpServletRequest request) {
        validateAdminToken(request);
        userService.deleteUser(id);
        return R.ok();
    }

    /**
     * 管理员修改密码
     */
    @PutMapping("/admin/password")
    public R<Void> updateAdminPassword(@RequestBody Map<String, String> params,
                                       HttpServletRequest request) {
        Long adminId = validateAdminToken(request);
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        if (oldPassword == null || oldPassword.isBlank()) {
            return R.fail("原密码不能为空");
        }
        if (newPassword == null || newPassword.isBlank()) {
            return R.fail("新密码不能为空");
        }
        userService.updateAdminPassword(adminId, oldPassword, newPassword);
        return R.ok();
    }

    /**
     * 校验管理员Token并返回adminId
     */
    private Long validateAdminToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BizException(401, "未登录或登录已过期");
        }
        String token = header.substring(7);
        if (!JwtUtil.isAdminToken(token)) {
            throw new BizException(403, "无管理员权限");
        }
        Long adminId = JwtUtil.getAdminId(token);
        if (adminId == null) {
            throw new BizException(401, "未登录或登录已过期");
        }
        return adminId;
    }
}

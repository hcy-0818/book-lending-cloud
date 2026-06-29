package com.booklend.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.booklend.common.dto.LoginDTO;
import com.booklend.common.dto.UserDTO;
import com.booklend.common.entity.Admin;
import com.booklend.common.entity.User;
import com.booklend.common.exception.BizException;
import com.booklend.common.utils.JwtUtil;
import com.booklend.user.mapper.AdminMapper;
import com.booklend.user.mapper.UserMapper;
import com.booklend.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final AdminMapper adminMapper;
    private final JdbcTemplate jdbcTemplate;

    private volatile boolean adminTableChecked = false;

    @Override
    public Map<String, Object> login(LoginDTO loginDTO) {
        ensureAdminTable();

        Admin admin = adminMapper.selectOne(
                new LambdaQueryWrapper<Admin>()
                        .eq(Admin::getUsername, loginDTO.getUsername())
        );
        if (admin == null) {
            throw new BizException("用户名或密码错误");
        }

        String encryptedPassword = DigestUtils.md5DigestAsHex(
                loginDTO.getPassword().getBytes(StandardCharsets.UTF_8)
        );
        if (!encryptedPassword.equals(admin.getPassword())) {
            throw new BizException("用户名或密码错误");
        }

        String token = JwtUtil.generateAdminToken(admin.getId(), admin.getUsername());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("adminId", admin.getId());
        result.put("username", admin.getUsername());
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> wxLogin(String openid) {
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getOpenid, openid)
        );

        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setName("微信用户");
            user.setOpenid(openid);
            user.setStudentNo("");
            user.setPhone("");
            userMapper.insert(user);
            isNewUser = true;
        }

        String token = JwtUtil.generateToken(user.getId(), user.getOpenid());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("isNewUser", isNewUser);
        result.put("user", user);
        return result;
    }

    @Override
    @Transactional
    public void updateInfo(UserDTO userDTO) {
        User user = userMapper.selectById(userDTO.getId());
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setName(userDTO.getName());
        user.setStudentNo(userDTO.getStudentNo());
        user.setPhone(userDTO.getPhone());
        user.setAvatar(userDTO.getAvatar());
        userMapper.updateById(user);
    }

    @Override
    public User getInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        return user;
    }

    @Override
    public Page<User> list(Integer pageNum, Integer pageSize) {
        Page<User> page = new Page<>(pageNum, pageSize);
        return userMapper.selectPage(page,
                new LambdaQueryWrapper<User>()
                        .orderByDesc(User::getCreateTime)
        );
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        userMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void updateAdminPassword(Long adminId, String oldPassword, String newPassword) {
        Admin admin = adminMapper.selectById(adminId);
        if (admin == null) {
            throw new BizException("管理员不存在");
        }

        String encryptedOldPassword = DigestUtils.md5DigestAsHex(
                oldPassword.getBytes(StandardCharsets.UTF_8)
        );
        if (!encryptedOldPassword.equals(admin.getPassword())) {
            throw new BizException("原密码错误");
        }

        admin.setPassword(DigestUtils.md5DigestAsHex(
                newPassword.getBytes(StandardCharsets.UTF_8)
        ));
        adminMapper.updateById(admin);
    }

    /**
     * 保障 admin 表存在，如不存在则建表并插入默认管理员
     */
    private void ensureAdminTable() {
        if (adminTableChecked) {
            return;
        }
        synchronized (this) {
            if (adminTableChecked) {
                return;
            }
            try {
                adminMapper.selectCount(null);
            } catch (Exception e) {
                log.info("admin 表不存在，正在自动创建...");
                jdbcTemplate.execute(
                        "CREATE TABLE IF NOT EXISTS admin (" +
                                "id BIGINT PRIMARY KEY," +
                                "username VARCHAR(50) NOT NULL," +
                                "password VARCHAR(64) NOT NULL," +
                                "create_time DATETIME" +
                                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4"
                );
                Admin defaultAdmin = new Admin();
                defaultAdmin.setUsername("admin");
                defaultAdmin.setPassword(
                        DigestUtils.md5DigestAsHex("admin123".getBytes(StandardCharsets.UTF_8))
                );
                adminMapper.insert(defaultAdmin);
                log.info("admin 表创建完成，默认管理员 admin/admin123");
            }
            adminTableChecked = true;
        }
    }
}

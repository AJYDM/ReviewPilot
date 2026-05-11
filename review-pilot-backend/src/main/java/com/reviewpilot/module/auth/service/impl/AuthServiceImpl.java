package com.reviewpilot.module.auth.service.impl;

import com.reviewpilot.common.exception.BizException;
import com.reviewpilot.common.security.JwtUtil;
import com.reviewpilot.common.security.SecurityUtil;
import com.reviewpilot.module.auth.dto.LoginDTO;
import com.reviewpilot.module.auth.dto.RegisterDTO;
import com.reviewpilot.module.auth.service.AuthService;
import com.reviewpilot.module.auth.vo.LoginVO;
import com.reviewpilot.module.user.entity.SysUser;
import com.reviewpilot.module.user.service.UserService;
import com.reviewpilot.module.user.vo.UserVO;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthServiceImpl(UserService userService, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Override
    public LoginVO login(LoginDTO dto) {
        SysUser user = userService.getByUsername(dto.getUsername());
        if (user == null || !passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BizException(403, "账号已被禁用");
        }
        return buildLoginVO(user);
    }

    @Override
    public LoginVO register(RegisterDTO dto) {
        if (userService.getByUsername(dto.getUsername()) != null) {
            throw new BizException(400, "用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(dto.getUsername());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setNickname(dto.getNickname() == null || dto.getNickname().isBlank() ? dto.getUsername() : dto.getNickname());
        user.setRole("USER");
        user.setStatus(1);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        userService.save(user);
        return buildLoginVO(user);
    }

    @Override
    public UserVO me() {
        return UserVO.from(SecurityUtil.currentUser().getUser());
    }

    private LoginVO buildLoginVO(SysUser user) {
        LoginVO vo = new LoginVO();
        vo.setToken(jwtUtil.generateToken(user.getId(), user.getUsername()));
        vo.setUser(UserVO.from(user));
        return vo;
    }
}

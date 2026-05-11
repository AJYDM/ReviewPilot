package com.reviewpilot.module.auth.controller;

import com.reviewpilot.common.result.ApiResult;
import com.reviewpilot.module.auth.dto.LoginDTO;
import com.reviewpilot.module.auth.dto.RegisterDTO;
import com.reviewpilot.module.auth.service.AuthService;
import com.reviewpilot.module.auth.vo.LoginVO;
import com.reviewpilot.module.user.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ApiResult<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return ApiResult.success(authService.login(dto));
    }

    @PostMapping("/register")
    public ApiResult<LoginVO> register(@Valid @RequestBody RegisterDTO dto) {
        return ApiResult.success(authService.register(dto));
    }

    @GetMapping("/me")
    public ApiResult<UserVO> me() {
        return ApiResult.success(authService.me());
    }
}

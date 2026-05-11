package com.reviewpilot.module.auth.service;

import com.reviewpilot.module.auth.dto.LoginDTO;
import com.reviewpilot.module.auth.dto.RegisterDTO;
import com.reviewpilot.module.auth.vo.LoginVO;
import com.reviewpilot.module.user.vo.UserVO;

public interface AuthService {

    LoginVO login(LoginDTO dto);

    LoginVO register(RegisterDTO dto);

    UserVO me();
}

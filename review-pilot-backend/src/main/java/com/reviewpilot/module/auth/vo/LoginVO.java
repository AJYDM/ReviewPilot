package com.reviewpilot.module.auth.vo;

import com.reviewpilot.module.user.vo.UserVO;
import lombok.Data;

@Data
public class LoginVO {

    private String token;
    private UserVO user;
}

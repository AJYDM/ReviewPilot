package com.reviewpilot.module.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.reviewpilot.module.user.entity.SysUser;

public interface UserService extends IService<SysUser> {

    SysUser getByUsername(String username);
}

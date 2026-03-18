package com.zxj.usercenter.service.user;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zxj.usercenter.domain.user.dto.UserLoginDTO;
import com.zxj.usercenter.domain.user.dto.UserRegisterDTO;
import com.zxj.usercenter.domain.user.entity.User;
import com.zxj.usercenter.domain.user.vo.LoginUserVO;
import com.zxj.usercenter.domain.user.vo.UserLoginVO;

public interface IUserService extends IService<User> {

    UserLoginVO login(UserLoginDTO userLoginDTO);

    boolean register(UserRegisterDTO userRegisterDTO);

    boolean logout(String token);

    LoginUserVO info(String token);
}

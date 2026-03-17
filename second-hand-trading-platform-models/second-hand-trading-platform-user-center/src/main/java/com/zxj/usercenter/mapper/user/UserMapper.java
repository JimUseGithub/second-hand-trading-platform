package com.zxj.usercenter.mapper.user;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zxj.usercenter.domain.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}


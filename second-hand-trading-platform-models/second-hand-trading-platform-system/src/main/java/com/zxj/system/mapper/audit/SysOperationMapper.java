package com.zxj.system.mapper.audit;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.zxj.system.domain.audit.SysOperation;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SysOperationMapper extends BaseMapper<SysOperation> {
}

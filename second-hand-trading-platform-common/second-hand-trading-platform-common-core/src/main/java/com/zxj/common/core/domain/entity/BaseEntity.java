package com.zxj.common.core.domain.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Getter;
import lombok.Setter;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Getter
@Setter
public class BaseEntity implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 创建人
     */
    @TableField(fill = FieldFill.INSERT) // MyBatisPlus 插入时自动填充
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT) // MyBatisPlus 插入时自动填充
    private LocalDateTime createTime;


    /**
     * 更新人
     */
    @TableField(fill = FieldFill.INSERT_UPDATE) // MyBatisPlus 更新或更新时自动填充
    private Long updateBy;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE) // MyBatisPlus 更新或更新时自动填充
    private LocalDateTime updateTime;
}

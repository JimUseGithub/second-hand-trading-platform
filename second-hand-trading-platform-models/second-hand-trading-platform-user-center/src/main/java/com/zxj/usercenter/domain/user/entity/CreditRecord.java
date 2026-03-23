package com.zxj.usercenter.domain.user.entity;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("tb_credit_record")
@Data
public class CreditRecord {

    public static final int TYPE_POSITIVE = 1;
    public static final int TYPE_NEGATIVE = 2;

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    private Long orderId;

    private Long raterId;

    private Long rateeId;

    private Integer type;

    private Integer scoreDelta;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}

package com.zxj.usercenter.domain.credit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreditRecordVO {

    private Long id;

    private Long orderId;

    private Long raterId;

    private Integer type;

    private Integer scoreDelta;

    private LocalDateTime createTime;
}

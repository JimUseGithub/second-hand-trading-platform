package com.zxj.usercenter.domain.credit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CreditRecordVO {

    private String id;

    private String orderId;

    private String raterId;

    private Integer type;

    private Integer scoreDelta;

    private LocalDateTime createTime;
}

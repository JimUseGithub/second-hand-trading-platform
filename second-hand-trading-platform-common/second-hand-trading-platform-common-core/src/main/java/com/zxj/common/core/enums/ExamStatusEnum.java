package com.zxj.common.core.enums;

import lombok.Getter;

@Getter
public enum ExamStatusEnum {
    /** 未发布 */
    NOT_PUBLISH(0, "未发布"),
    /** 已发布 */
    PUBLISHED(1, "已发布"),

    ;

    private final Integer value;
    private final String desc;

    ExamStatusEnum(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}

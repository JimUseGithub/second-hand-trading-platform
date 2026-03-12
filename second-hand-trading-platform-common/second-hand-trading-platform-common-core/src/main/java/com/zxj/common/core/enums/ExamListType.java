package com.zxj.common.core.enums;

import lombok.Getter;

/**
 * 竞赛列表类型
 */
@Getter
public enum ExamListType {
    /**
     * 未完赛
     */
    EXAM_UN_FINISH_LIST(0, "未完赛"),
    /**
     * 历史竞赛
     */
    EXAM_HISTORY_LIST(1, "历史竞赛"),

    /**
     * 用户竞赛
     */
    USER_EXAM_LIST(2, "用户竞赛");
    ;

    private final Integer value;
    private final String desc;

    ExamListType(Integer value, String desc) {
        this.value = value;
        this.desc = desc;
    }
}

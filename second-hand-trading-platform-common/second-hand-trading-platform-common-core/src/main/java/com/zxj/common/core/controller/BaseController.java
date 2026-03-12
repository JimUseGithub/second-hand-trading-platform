package com.zxj.common.core.controller;

import com.zxj.common.core.domain.R;

public class BaseController {


    /**
     * 数据库操作返回结果转换为R
     * @param rows 数据库操作返回结果, 影响的行数, 大于0返回成功, 否则返回失败
     * @return R
     */
    public R<Void> toR(int rows) {
        return rows > 0 ? R.ok() : R.fail();
    }


    /**
     * boolean结果转换为R
     * @param result boolean结果, true 返回成功, false 返回失败
     * @return R
     */
    public R<Void> toR(boolean result) {
        return result ? R.ok() : R.fail();
    }


}
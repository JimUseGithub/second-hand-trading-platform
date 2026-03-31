package com.zxj.common.core.domain.vo;

import cn.hutool.core.collection.CollUtil;
import com.zxj.common.core.domain.qo.PageQuery;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "分页数据结果")
public class PageVO<T> {
    @Schema(description = "总记录数")
    protected String total;  // 总记录数
    @Schema(description = "总页数")
    protected String pages; // 总页数
    @Schema(description = "列表数据")
    protected List<T> list; // 列表数据

    /**
     * 空数据
     * @param total 总记录数
     * @param pages 总页数
     * @return PageVO
     * @param <T> 列表元素数据类型
     */
    public static <T> PageVO<T> empty(Long total, Long pages) {
        return new PageVO<>(String.valueOf(total), String.valueOf(pages), CollUtil.empty(List.class));
    }

    /**
     * 空数据
     * @return PageVO
     * @param <T> 列表元素数据类型
     */
    public static <T> PageVO<T> empty() {
        return new PageVO<>("0", "0", CollUtil.empty(List.class));
    }

    /**
     * 封装分页数据。{@code total} 为符合查询条件的总记录数（与 pageNum 无关）；{@code pages = ceil(total / pageSize)}。
     *
     * @param list     当前页列表（可与 mapper 原始 Page 类型不同，但 total/pageSize 须来自 PageHelper 分页结果）
     * @param total    总条数
     * @param pageSize 每页条数（须与本次分页查询一致）
     */
    public static <T> PageVO<T> of(List<T> list, long total, int pageSize) {
        int ps = pageSize < 1 ? PageQuery.DEFAULT_PAGE_SIZE : pageSize;
        long pages = total <= 0 ? 0 : (total + ps - 1) / ps;
        return new PageVO<>(String.valueOf(total), String.valueOf(pages), list);
    }
}

package com.zxj.trade.controller.category;

import com.zxj.common.core.domain.R;
import com.zxj.trade.domain.category.vo.GoodsCategoryVO;
import com.zxj.trade.service.category.IGoodsCategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/goods-category")
@Tag(name = "商品分类（C端）", description = "分类列表等")
@RequiredArgsConstructor
public class GoodsCategoryController {

    private final IGoodsCategoryService goodsCategoryService;

    @GetMapping("/list")
    @Operation(summary = "分类列表（按排序）")
    public R<List<GoodsCategoryVO>> list() {
        return R.ok(goodsCategoryService.listAll());
    }
}

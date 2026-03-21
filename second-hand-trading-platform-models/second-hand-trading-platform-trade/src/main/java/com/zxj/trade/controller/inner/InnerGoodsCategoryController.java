package com.zxj.trade.controller.inner;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.trade.domain.category.dto.GoodsCategoryAddDTO;
import com.zxj.trade.domain.category.dto.GoodsCategoryEditDTO;
import com.zxj.trade.domain.category.dto.GoodsCategorySortDTO;
import com.zxj.trade.domain.category.vo.GoodsCategoryVO;
import com.zxj.trade.service.category.IGoodsCategoryService;
import com.zxj.trade.support.AdminAuthSupport;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/inner/goods-category")
@Tag(name = "商品分类（内部）", description = "供 system-service 调用的分类管理")
@RequiredArgsConstructor
@Validated
public class InnerGoodsCategoryController {

    private final IGoodsCategoryService goodsCategoryService;
    private final AdminAuthSupport adminAuthSupport;

    @GetMapping("/list")
    @Operation(summary = "分类列表")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<List<GoodsCategoryVO>> list(@RequestHeader(HttpConstants.AUTHENTICATION) String token) {
        adminAuthSupport.assertAdmin();
        return R.ok(goodsCategoryService.listAll());
    }

    @PostMapping("/add")
    @Operation(summary = "新增分类")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> add(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                       @Valid @RequestBody GoodsCategoryAddDTO dto) {
        adminAuthSupport.assertAdmin();
        goodsCategoryService.add(dto);
        return R.ok();
    }

    @PutMapping("/edit")
    @Operation(summary = "编辑分类")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> edit(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @Valid @RequestBody GoodsCategoryEditDTO dto) {
        adminAuthSupport.assertAdmin();
        goodsCategoryService.edit(dto);
        return R.ok();
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分类")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> delete(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @RequestParam Long categoryId) {
        adminAuthSupport.assertAdmin();
        goodsCategoryService.delete(categoryId);
        return R.ok();
    }

    @PostMapping("/sort")
    @Operation(summary = "批量排序")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> sort(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @Valid @RequestBody GoodsCategorySortDTO dto) {
        adminAuthSupport.assertAdmin();
        goodsCategoryService.sort(dto);
        return R.ok();
    }
}

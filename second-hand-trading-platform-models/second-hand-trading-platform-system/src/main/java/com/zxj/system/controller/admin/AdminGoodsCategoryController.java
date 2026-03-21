package com.zxj.system.controller.admin;

import com.zxj.api.trade.dto.GoodsCategoryAddDTO;
import com.zxj.api.trade.dto.GoodsCategoryEditDTO;
import com.zxj.api.trade.dto.GoodsCategorySortDTO;
import com.zxj.api.trade.vo.GoodsCategoryVO;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.system.integration.trade.TradeServiceClient;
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
@RequestMapping("/goods-category")
@Tag(name = "管理端-商品分类", description = "转发 trade-service 分类管理")
@RequiredArgsConstructor
@Validated
public class AdminGoodsCategoryController {

    private final TradeServiceClient tradeServiceClient;

    @GetMapping("/list")
    @Operation(summary = "分类列表")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<List<GoodsCategoryVO>> list(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token) {
        return tradeServiceClient.categoryList(token);
    }

    @PostMapping("/add")
    @Operation(summary = "新增分类")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> add(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                       @Valid @RequestBody GoodsCategoryAddDTO dto) {
        return tradeServiceClient.categoryAdd(token, dto);
    }

    @PutMapping("/edit")
    @Operation(summary = "编辑分类")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> edit(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                        @Valid @RequestBody GoodsCategoryEditDTO dto) {
        return tradeServiceClient.categoryEdit(token, dto);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除分类")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> delete(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                          @RequestParam Long categoryId) {
        return tradeServiceClient.categoryDelete(token, categoryId);
    }

    @PostMapping("/sort")
    @Operation(summary = "批量排序")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> sort(@RequestHeader(value = HttpConstants.AUTHENTICATION, required = false) String token,
                        @Valid @RequestBody GoodsCategorySortDTO dto) {
        return tradeServiceClient.categorySort(token, dto);
    }
}

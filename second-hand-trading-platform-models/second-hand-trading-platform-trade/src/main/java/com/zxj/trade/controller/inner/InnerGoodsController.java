package com.zxj.trade.controller.inner;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.trade.domain.goods.dto.InnerGoodsAddDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsEditDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsPageQueryDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsStatusDTO;
import com.zxj.trade.domain.goods.vo.GoodsDetailVO;
import com.zxj.trade.domain.goods.vo.GoodsListItemVO;
import com.zxj.trade.service.goods.IGoodsService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inner/goods")
@Tag(name = "商品（内部）", description = "供 system-service 全量管理商品")
@RequiredArgsConstructor
@Validated
public class InnerGoodsController {

    private final IGoodsService goodsService;
    private final AdminAuthSupport adminAuthSupport;

    @GetMapping("/page")
    @Operation(summary = "商品分页")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<GoodsListItemVO>> page(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                           @Valid InnerGoodsPageQueryDTO query) {
        adminAuthSupport.assertAdmin();
        return R.ok(goodsService.pageAdmin(query));
    }

    @GetMapping("/detail/{goodsId}")
    @Operation(summary = "商品详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<GoodsDetailVO> detail(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                   @PathVariable Long goodsId) {
        adminAuthSupport.assertAdmin();
        return R.ok(goodsService.detailAdmin(goodsId));
    }

    @PostMapping("/add")
    @Operation(summary = "新增商品（含官方活动 source=2）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> add(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                       @Valid @RequestBody InnerGoodsAddDTO dto) {
        adminAuthSupport.assertAdmin();
        goodsService.addByAdmin(dto);
        return R.ok();
    }

    @PutMapping("/edit")
    @Operation(summary = "编辑商品")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> edit(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @Valid @RequestBody InnerGoodsEditDTO dto) {
        adminAuthSupport.assertAdmin();
        goodsService.editByAdmin(dto);
        return R.ok();
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商品（已下单不可删）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> delete(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @RequestParam Long goodsId) {
        adminAuthSupport.assertAdmin();
        goodsService.deleteByAdmin(goodsId);
        return R.ok();
    }

    @PutMapping("/status")
    @Operation(summary = "强制上下架（0上架/1下架，已下单不可改）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> status(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @Valid @RequestBody InnerGoodsStatusDTO dto) {
        adminAuthSupport.assertAdmin();
        goodsService.updateStatusByAdmin(dto);
        return R.ok();
    }
}

package com.zxj.trade.controller.goods;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.trade.domain.goods.dto.GoodsEditDTO;
import com.zxj.trade.domain.goods.dto.GoodsMyListQueryDTO;
import com.zxj.trade.domain.goods.dto.GoodsPublicListQueryDTO;
import com.zxj.trade.domain.goods.dto.GoodsPublishDTO;
import com.zxj.trade.domain.goods.vo.GoodsDetailVO;
import com.zxj.trade.domain.goods.vo.GoodsListItemVO;
import com.zxj.trade.service.goods.IGoodsService;
import com.zxj.trade.support.OrdinaryUserSupport;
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
@RequestMapping("/goods")
@Tag(name = "商品（C端）", description = "用户发布与管理自己的商品")
@RequiredArgsConstructor
@Validated
public class GoodsController {

    private final IGoodsService goodsService;
    private final OrdinaryUserSupport ordinaryUserSupport;

    @GetMapping("/list")
    @Operation(summary = "商品列表（仅上架，支持分类与标题模糊）")
    public R<PageVO<GoodsListItemVO>> list(@Valid GoodsPublicListQueryDTO query) {
        return R.ok(goodsService.pagePublic(query));
    }

    @GetMapping("/detail/{goodsId}")
    @Operation(summary = "商品详情（仅上架）")
    public R<GoodsDetailVO> detail(@PathVariable Long goodsId) {
        return R.ok(goodsService.detailPublic(goodsId));
    }

    @GetMapping("/my")
    @Operation(summary = "我的商品分页")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<GoodsListItemVO>> my(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                         @Valid GoodsMyListQueryDTO query) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        return R.ok(goodsService.pageMine(uid, query));
    }

    @GetMapping("/my/detail/{goodsId}")
    @Operation(summary = "我的商品详情（含下架等状态）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<GoodsDetailVO> myDetail(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                     @PathVariable Long goodsId) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        return R.ok(goodsService.detailForSeller(goodsId, uid));
    }

    @PostMapping("/publish")
    @Operation(summary = "发布商品（需实名认证）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> publish(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                           @Valid @RequestBody GoodsPublishDTO dto) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        goodsService.publish(token, uid, dto);
        return R.ok();
    }

    @PutMapping("/edit")
    @Operation(summary = "编辑自己的商品")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> edit(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @Valid @RequestBody GoodsEditDTO dto) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        goodsService.editBySeller(token, uid, dto);
        return R.ok();
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除自己的商品（仅已下架）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> delete(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @RequestParam Long goodsId) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        goodsService.deleteBySeller(uid, goodsId);
        return R.ok();
    }

    @PutMapping("/up")
    @Operation(summary = "上架自己的商品（需实名认证，从已下架恢复）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> up(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                      @RequestParam Long goodsId) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        goodsService.shelfUpBySeller(token, uid, goodsId);
        return R.ok();
    }

    @PutMapping("/down")
    @Operation(summary = "下架自己的商品")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> down(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @RequestParam Long goodsId) {
        long uid = ordinaryUserSupport.requireOrdinaryUserId();
        goodsService.shelfDownBySeller(uid, goodsId);
        return R.ok();
    }
}

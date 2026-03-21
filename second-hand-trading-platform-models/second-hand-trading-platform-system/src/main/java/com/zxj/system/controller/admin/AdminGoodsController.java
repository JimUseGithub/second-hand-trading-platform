package com.zxj.system.controller.admin;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.system.integration.trade.TradeServiceClient;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsAddDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsEditDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsPageQueryDTO;
import com.zxj.system.integration.trade.dto.TradeInnerGoodsStatusDTO;
import com.zxj.system.integration.trade.vo.TradeGoodsDetailVO;
import com.zxj.system.integration.trade.vo.TradeGoodsListItemVO;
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
@Tag(name = "管理端-商品", description = "转发 trade-service 商品管理")
@RequiredArgsConstructor
@Validated
public class AdminGoodsController {

    private final TradeServiceClient tradeServiceClient;

    @GetMapping("/page")
    @Operation(summary = "商品分页")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<PageVO<TradeGoodsListItemVO>> page(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                                @Valid TradeInnerGoodsPageQueryDTO query) {
        return tradeServiceClient.goodsPage(token, query);
    }

    @GetMapping("/detail/{goodsId}")
    @Operation(summary = "商品详情")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<TradeGoodsDetailVO> detail(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                                        @PathVariable Long goodsId) {
        return tradeServiceClient.goodsDetail(token, goodsId);
    }

    @PostMapping("/add")
    @Operation(summary = "新增商品（含官方活动 source=2）")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> add(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                       @Valid @RequestBody TradeInnerGoodsAddDTO dto) {
        return tradeServiceClient.goodsAdd(token, dto);
    }

    @PutMapping("/edit")
    @Operation(summary = "编辑商品")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> edit(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                        @Valid @RequestBody TradeInnerGoodsEditDTO dto) {
        return tradeServiceClient.goodsEdit(token, dto);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除商品")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> delete(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @RequestParam Long goodsId) {
        return tradeServiceClient.goodsDelete(token, goodsId);
    }

    @PutMapping("/status")
    @Operation(summary = "强制上下架")
    @Parameter(name = HttpConstants.AUTHENTICATION, description = "管理员 jwt token", required = true, in = ParameterIn.HEADER)
    public R<Void> status(@RequestHeader(HttpConstants.AUTHENTICATION) String token,
                          @Valid @RequestBody TradeInnerGoodsStatusDTO dto) {
        return tradeServiceClient.goodsStatus(token, dto);
    }
}

package com.zxj.trade.domain.goods.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "发布商品（C端）")
public class GoodsPublishDTO {

    @NotNull(message = "分类不能为空")
    @Schema(description = "分类id")
    private Long categoryId;

    @NotBlank
    @Size(min = 10, max = 30, message = "标题长度为10-30个字符")
    @Schema(description = "标题")
    private String title;

    @NotNull(message = "成色不能为空")
    @Min(1)
    @Max(10)
    @Schema(description = "成色等级")
    private Integer conditionLevel;

    @NotNull(message = "价格不能为空")
    @Min(1)
    @Schema(description = "积分价格")
    private Integer price;

    @NotBlank
    @Size(min = 20, max = 200, message = "详情长度为20-200个字符")
    @Schema(description = "详情")
    private String detail;

    @NotNull(message = "交易方式不能为空")
    @Min(1)
    @Max(2)
    @Schema(description = "交易方式：1-当面交易，2-线下自提")
    private Integer tradeType;

    @NotEmpty(message = "请上传商品图片")
    @Size(min = 1, max = 5, message = "图片数量为1-5张")
    @Schema(description = "图片路径列表（按展示顺序）")
    private List<@NotBlank String> images;
}

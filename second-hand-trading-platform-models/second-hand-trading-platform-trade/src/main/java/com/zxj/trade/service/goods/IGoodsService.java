package com.zxj.trade.service.goods;

import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.trade.domain.goods.dto.GoodsEditDTO;
import com.zxj.trade.domain.goods.dto.GoodsMyListQueryDTO;
import com.zxj.trade.domain.goods.dto.GoodsPublicListQueryDTO;
import com.zxj.trade.domain.goods.dto.GoodsPublishDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsAddDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsEditDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsPageQueryDTO;
import com.zxj.trade.domain.goods.dto.InnerGoodsStatusDTO;
import com.zxj.trade.domain.goods.vo.GoodsDetailVO;
import com.zxj.trade.domain.goods.vo.GoodsListItemVO;

public interface IGoodsService {

    void publish(String authorizationHeader, long userId, GoodsPublishDTO dto);

    void editBySeller(String authorizationHeader, long userId, GoodsEditDTO dto);

    void deleteBySeller(long userId, Long goodsId);

    void shelfUpBySeller(String authorizationHeader, long userId, Long goodsId);

    void shelfDownBySeller(long userId, Long goodsId);

    PageVO<GoodsListItemVO> pagePublic(GoodsPublicListQueryDTO query);

    PageVO<GoodsListItemVO> pageMine(long userId, GoodsMyListQueryDTO query);

    GoodsDetailVO detailPublic(Long goodsId);

    GoodsDetailVO detailForSeller(Long goodsId, long userId);

    PageVO<GoodsListItemVO> pageAdmin(InnerGoodsPageQueryDTO query);

    GoodsDetailVO detailAdmin(Long goodsId);

    void addByAdmin(InnerGoodsAddDTO dto);

    void editByAdmin(InnerGoodsEditDTO dto);

    void deleteByAdmin(Long goodsId);

    void updateStatusByAdmin(InnerGoodsStatusDTO dto);
}

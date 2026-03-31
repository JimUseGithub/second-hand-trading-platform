package com.zxj.trade.service.goods.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.zxj.common.core.domain.vo.PageVO;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.trade.client.UserCertificationClient;
import com.zxj.trade.domain.category.entity.GoodsCategory;
import com.zxj.trade.domain.goods.dto.GoodsEditDTO;
import com.zxj.trade.domain.goods.dto.GoodsMyListQueryDTO;
import com.zxj.trade.domain.goods.dto.GoodsPublicListQueryDTO;
import com.zxj.trade.domain.goods.dto.GoodsPublishDTO;
import com.zxj.api.trade.dto.InnerGoodsAddDTO;
import com.zxj.api.trade.dto.InnerGoodsEditDTO;
import com.zxj.api.trade.dto.InnerGoodsPageQueryDTO;
import com.zxj.api.trade.dto.InnerGoodsStatusDTO;
import com.zxj.trade.domain.goods.entity.Goods;
import com.zxj.trade.domain.goods.entity.GoodsImage;
import com.zxj.api.trade.vo.GoodsDetailVO;
import com.zxj.api.trade.vo.GoodsListItemVO;
import com.zxj.trade.mapper.category.GoodsCategoryMapper;
import com.zxj.trade.mapper.goods.GoodsImageMapper;
import com.zxj.trade.mapper.goods.GoodsMapper;
import com.zxj.trade.service.goods.IGoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements IGoodsService {

    private final GoodsMapper goodsMapper;
    private final GoodsImageMapper goodsImageMapper;
    private final GoodsCategoryMapper goodsCategoryMapper;
    private final UserCertificationClient userCertificationClient;

    @Value("${zxj.official.seller-user-id:1}")
    private Long officialSellerUserId;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(String authorizationHeader, long userId, GoodsPublishDTO dto) {
        userCertificationClient.assertCertified(authorizationHeader);
        assertCategoryExists(dto.getCategoryId());
        Goods g = new Goods();
        g.setSellerId(userId);
        g.setCategoryId(dto.getCategoryId());
        g.setTitle(dto.getTitle().trim());
        g.setConditionLevel(dto.getConditionLevel());
        g.setPrice(dto.getPrice());
        g.setDetail(dto.getDetail().trim());
        g.setTradeType(dto.getTradeType());
        g.setStatus(Goods.STATUS_ON_SHELF);
        g.setSource(Goods.SOURCE_USER);
        if (goodsMapper.insert(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
        replaceImages(g.getGoodsId(), dto.getImages());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editBySeller(String authorizationHeader, long userId, GoodsEditDTO dto) {
        userCertificationClient.assertCertified(authorizationHeader);
        Goods g = loadOwnedGoods(dto.getGoodsId(), userId);
        assertNotOrdered(g);
        assertCategoryExists(dto.getCategoryId());
        g.setCategoryId(dto.getCategoryId());
        g.setTitle(dto.getTitle().trim());
        g.setConditionLevel(dto.getConditionLevel());
        g.setPrice(dto.getPrice());
        g.setDetail(dto.getDetail().trim());
        g.setTradeType(dto.getTradeType());
        if (goodsMapper.updateById(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
        replaceImages(g.getGoodsId(), dto.getImages());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteBySeller(long userId, Long goodsId) {
        Goods g = loadOwnedGoods(goodsId, userId);
        if (!Objects.equals(g.getStatus(), Goods.STATUS_OFF_SHELF)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
        goodsImageMapper.delete(Wrappers.<GoodsImage>lambdaQuery().eq(GoodsImage::getGoodsId, goodsId));
        if (goodsMapper.deleteById(goodsId) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shelfUpBySeller(String authorizationHeader, long userId, Long goodsId) {
        userCertificationClient.assertCertified(authorizationHeader);
        Goods g = loadOwnedGoods(goodsId, userId);
        assertNotOrdered(g);
        if (!Objects.equals(g.getStatus(), Goods.STATUS_OFF_SHELF)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
        g.setStatus(Goods.STATUS_ON_SHELF);
        if (goodsMapper.updateById(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shelfDownBySeller(long userId, Long goodsId) {
        Goods g = loadOwnedGoods(goodsId, userId);
        assertNotOrdered(g);
        if (!Objects.equals(g.getStatus(), Goods.STATUS_ON_SHELF)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
        g.setStatus(Goods.STATUS_OFF_SHELF);
        if (goodsMapper.updateById(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    public PageVO<GoodsListItemVO> pagePublic(GoodsPublicListQueryDTO query) {
        PageHelper.startPage(query.getPageNo(), query.getPageSize());
        List<Goods> list = goodsMapper.selectList(
                Wrappers.<Goods>lambdaQuery()
                        .eq(Goods::getStatus, Goods.STATUS_ON_SHELF)
                        .eq(query.getCategoryId() != null, Goods::getCategoryId, query.getCategoryId())
                        .like(StrUtil.isNotBlank(query.getKeyword()), Goods::getTitle, query.getKeyword())
                        .orderByDesc(Goods::getCreateTime)
        );
        return toPageVo(list);
    }

    @Override
    public PageVO<GoodsListItemVO> pageMine(long userId, GoodsMyListQueryDTO query) {
        PageHelper.startPage(query.getPageNo(), query.getPageSize());
        List<Goods> list = goodsMapper.selectList(
                Wrappers.<Goods>lambdaQuery()
                        .eq(Goods::getSellerId, userId)
                        .eq(query.getStatus() != null, Goods::getStatus, query.getStatus())
                        .orderByDesc(Goods::getCreateTime)
        );
        return toPageVo(list);
    }

    @Override
    public GoodsDetailVO detailPublic(Long goodsId) {
        Goods g = goodsMapper.selectById(goodsId);
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (!Objects.equals(g.getStatus(), Goods.STATUS_ON_SHELF)) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        return toDetailVo(g);
    }

    @Override
    public GoodsDetailVO detailForSeller(Long goodsId, long userId) {
        Goods g = loadOwnedGoods(goodsId, userId);
        return toDetailVo(g);
    }

    @Override
    public PageVO<GoodsListItemVO> pageAdmin(InnerGoodsPageQueryDTO query) {
        PageHelper.startPage(query.getPageNo(), query.getPageSize());
        List<Goods> list = goodsMapper.selectList(
                Wrappers.<Goods>lambdaQuery()
                        .eq(query.getCategoryId() != null, Goods::getCategoryId, query.getCategoryId())
                        .like(StrUtil.isNotBlank(query.getKeyword()), Goods::getTitle, query.getKeyword())
                        .eq(query.getStatus() != null, Goods::getStatus, query.getStatus())
                        .eq(query.getSource() != null, Goods::getSource, query.getSource())
                        .eq(query.getSellerId() != null, Goods::getSellerId, query.getSellerId())
                        .orderByDesc(Goods::getCreateTime)
        );
        return toPageVo(list);
    }

    @Override
    public GoodsDetailVO detailAdmin(Long goodsId) {
        Goods g = goodsMapper.selectById(goodsId);
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        return toDetailVo(g);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addByAdmin(InnerGoodsAddDTO dto) {
        assertCategoryExists(dto.getCategoryId());
        int source = dto.getSource();
        long sellerId;
        if (source == Goods.SOURCE_OFFICIAL) {
            sellerId = officialSellerUserId;
        } else if (source == Goods.SOURCE_USER) {
            if (dto.getSellerId() == null) {
                throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
            }
            sellerId = dto.getSellerId();
        } else {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        int st = dto.getStatus() != null ? dto.getStatus() : Goods.STATUS_ON_SHELF;
        if (st != Goods.STATUS_ON_SHELF && st != Goods.STATUS_OFF_SHELF) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        Goods g = new Goods();
        g.setSellerId(sellerId);
        g.setCategoryId(dto.getCategoryId());
        g.setTitle(dto.getTitle().trim());
        g.setConditionLevel(dto.getConditionLevel());
        g.setPrice(dto.getPrice());
        g.setDetail(dto.getDetail().trim());
        g.setTradeType(dto.getTradeType());
        g.setStatus(st);
        g.setSource(source);
        if (goodsMapper.insert(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
        replaceImages(g.getGoodsId(), dto.getImages());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editByAdmin(InnerGoodsEditDTO dto) {
        Goods g = goodsMapper.selectById(dto.getGoodsId());
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        assertNotOrdered(g);
        assertCategoryExists(dto.getCategoryId());
        int source = dto.getSource();
        long sellerId;
        if (source == Goods.SOURCE_OFFICIAL) {
            sellerId = officialSellerUserId;
        } else if (source == Goods.SOURCE_USER) {
            if (dto.getSellerId() == null) {
                throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
            }
            sellerId = dto.getSellerId();
        } else {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        g.setSellerId(sellerId);
        g.setCategoryId(dto.getCategoryId());
        g.setTitle(dto.getTitle().trim());
        g.setConditionLevel(dto.getConditionLevel());
        g.setPrice(dto.getPrice());
        g.setDetail(dto.getDetail().trim());
        g.setTradeType(dto.getTradeType());
        g.setSource(source);
        if (goodsMapper.updateById(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
        replaceImages(g.getGoodsId(), dto.getImages());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByAdmin(Long goodsId) {
        Goods g = goodsMapper.selectById(goodsId);
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (Objects.equals(g.getStatus(), Goods.STATUS_ORDERED)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
        goodsImageMapper.delete(Wrappers.<GoodsImage>lambdaQuery().eq(GoodsImage::getGoodsId, goodsId));
        if (goodsMapper.deleteById(goodsId) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatusByAdmin(InnerGoodsStatusDTO dto) {
        Goods g = goodsMapper.selectById(dto.getGoodsId());
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (Objects.equals(g.getStatus(), Goods.STATUS_ORDERED)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
        int st = dto.getStatus();
        if (st != Goods.STATUS_ON_SHELF && st != Goods.STATUS_OFF_SHELF) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        g.setStatus(st);
        if (goodsMapper.updateById(g) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    private Goods loadOwnedGoods(Long goodsId, long userId) {
        if (goodsId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        Goods g = goodsMapper.selectById(goodsId);
        if (g == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        if (!Objects.equals(g.getSellerId(), userId)) {
            throw new ServiceException(ResultCode.FAILED_UNAUTHORIZED);
        }
        return g;
    }

    private void assertNotOrdered(Goods g) {
        if (Objects.equals(g.getStatus(), Goods.STATUS_ORDERED)) {
            throw new ServiceException(ResultCode.FAILED_GOODS_STATUS_CONFLICT);
        }
    }

    private void assertCategoryExists(Long categoryId) {
        if (categoryId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        GoodsCategory c = goodsCategoryMapper.selectById(categoryId);
        if (c == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
    }

    private void replaceImages(Long goodsId, List<String> paths) {
        goodsImageMapper.delete(Wrappers.<GoodsImage>lambdaQuery().eq(GoodsImage::getGoodsId, goodsId));
        int sort = 0;
        for (String p : paths) {
            if (StrUtil.isBlank(p)) {
                continue;
            }
            GoodsImage img = new GoodsImage();
            img.setGoodsId(goodsId);
            img.setImagePath(p.trim());
            img.setSort(sort++);
            goodsImageMapper.insert(img);
        }
    }

    private GoodsDetailVO toDetailVo(Goods g) {
        GoodsDetailVO vo = BeanUtil.copyProperties(g, GoodsDetailVO.class);
        vo.setGoodsId(g.getGoodsId() == null ? null : String.valueOf(g.getGoodsId()));
        vo.setSellerId(g.getSellerId() == null ? null : String.valueOf(g.getSellerId()));
        vo.setCategoryId(g.getCategoryId() == null ? null : String.valueOf(g.getCategoryId()));
        GoodsCategory cat = goodsCategoryMapper.selectById(g.getCategoryId());
        vo.setCategoryName(cat == null ? null : cat.getName());
        List<GoodsImage> imgs = goodsImageMapper.selectList(
                Wrappers.<GoodsImage>lambdaQuery()
                        .eq(GoodsImage::getGoodsId, g.getGoodsId())
                        .orderByAsc(GoodsImage::getSort)
        );
        vo.setImages(imgs.stream().map(GoodsImage::getImagePath).collect(Collectors.toList()));
        return vo;
    }

    private PageVO<GoodsListItemVO> toPageVo(List<Goods> list) {
        PageInfo<Goods> pi = new PageInfo<>(list);
        long total = pi.getTotal();
        int pageSize = pi.getPageSize();
        if (total <= 0) {
            return PageVO.empty();
        }
        if (list == null || list.isEmpty()) {
            return PageVO.of(Collections.emptyList(), total, pageSize);
        }
        List<Long> ids = list.stream().map(Goods::getGoodsId).toList();
        Map<Long, String> covers = loadCoverMap(ids);
        Map<Long, String> catNames = loadCategoryNameMap(
                list.stream().map(Goods::getCategoryId).distinct().toList()
        );
        List<GoodsListItemVO> vos = new ArrayList<>();
        for (Goods g : list) {
            GoodsListItemVO vo = BeanUtil.copyProperties(g, GoodsListItemVO.class);
            vo.setGoodsId(g.getGoodsId() == null ? null : String.valueOf(g.getGoodsId()));
            vo.setCategoryId(g.getCategoryId() == null ? null : String.valueOf(g.getCategoryId()));
            vo.setCategoryName(catNames.get(g.getCategoryId()));
            vo.setCoverImage(covers.get(g.getGoodsId()));
            vos.add(vo);
        }
        return PageVO.of(vos, total, pageSize);
    }

    private Map<Long, String> loadCoverMap(List<Long> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return Map.of();
        }
        List<GoodsImage> imgs = goodsImageMapper.selectList(
                Wrappers.<GoodsImage>lambdaQuery()
                        .in(GoodsImage::getGoodsId, goodsIds)
                        .orderByAsc(GoodsImage::getGoodsId)
                        .orderByAsc(GoodsImage::getSort)
        );
        Map<Long, String> map = new HashMap<>();
        for (GoodsImage img : imgs) {
            map.putIfAbsent(img.getGoodsId(), img.getImagePath());
        }
        return map;
    }

    private Map<Long, String> loadCategoryNameMap(List<Long> categoryIds) {
        if (categoryIds == null || categoryIds.isEmpty()) {
            return Map.of();
        }
        List<Long> ids = categoryIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Map.of();
        }
        List<GoodsCategory> cats = goodsCategoryMapper.selectList(
                Wrappers.<GoodsCategory>lambdaQuery().in(GoodsCategory::getCategoryId, ids)
        );
        Map<Long, String> map = new HashMap<>();
        for (GoodsCategory c : cats) {
            map.put(c.getCategoryId(), c.getName());
        }
        return map;
    }
}

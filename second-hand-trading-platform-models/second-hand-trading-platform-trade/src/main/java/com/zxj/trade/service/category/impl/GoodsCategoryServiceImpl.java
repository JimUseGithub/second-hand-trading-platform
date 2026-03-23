package com.zxj.trade.service.category.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import com.zxj.api.trade.dto.GoodsCategoryAddDTO;
import com.zxj.api.trade.dto.GoodsCategoryEditDTO;
import com.zxj.api.trade.dto.GoodsCategorySortDTO;
import com.zxj.api.trade.dto.GoodsCategorySortItemDTO;
import com.zxj.api.trade.vo.GoodsCategoryVO;
import com.zxj.trade.domain.category.entity.GoodsCategory;
import com.zxj.trade.domain.goods.entity.Goods;
import com.zxj.trade.mapper.category.GoodsCategoryMapper;
import com.zxj.trade.mapper.goods.GoodsMapper;
import com.zxj.trade.service.category.IGoodsCategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GoodsCategoryServiceImpl implements IGoodsCategoryService {

    private final GoodsCategoryMapper goodsCategoryMapper;
    private final GoodsMapper goodsMapper;

    @Override
    public List<GoodsCategoryVO> listAll() {
        List<GoodsCategory> list = goodsCategoryMapper.selectList(
                Wrappers.<GoodsCategory>lambdaQuery()
                        .orderByAsc(GoodsCategory::getSort)
                        .orderByAsc(GoodsCategory::getCategoryId)
        );
        return list.stream().map(c -> {
            GoodsCategoryVO vo = BeanUtil.copyProperties(c, GoodsCategoryVO.class);
            vo.setCategoryId(c.getCategoryId() == null ? null : String.valueOf(c.getCategoryId()));
            return vo;
        }).toList();
    }

    @Override
    public void add(GoodsCategoryAddDTO dto) {
        Long dup = goodsCategoryMapper.selectCount(
                Wrappers.<GoodsCategory>lambdaQuery().eq(GoodsCategory::getName, dto.getName().trim())
        );
        if (dup != null && dup > 0) {
            throw new ServiceException(ResultCode.FAILED_ALREADY_EXISTS);
        }
        GoodsCategory c = new GoodsCategory();
        c.setName(dto.getName().trim());
        c.setSort(dto.getSort() != null ? dto.getSort() : 0);
        if (goodsCategoryMapper.insert(c) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    public void edit(GoodsCategoryEditDTO dto) {
        GoodsCategory exist = goodsCategoryMapper.selectById(dto.getCategoryId());
        if (exist == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        Long dup = goodsCategoryMapper.selectCount(
                Wrappers.<GoodsCategory>lambdaQuery()
                        .eq(GoodsCategory::getName, dto.getName().trim())
                        .ne(GoodsCategory::getCategoryId, dto.getCategoryId())
        );
        if (dup != null && dup > 0) {
            throw new ServiceException(ResultCode.FAILED_ALREADY_EXISTS);
        }
        exist.setName(dto.getName().trim());
        exist.setSort(dto.getSort());
        if (goodsCategoryMapper.updateById(exist) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    public void delete(Long categoryId) {
        if (categoryId == null) {
            throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
        }
        GoodsCategory exist = goodsCategoryMapper.selectById(categoryId);
        if (exist == null) {
            throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
        }
        Long cnt = goodsMapper.selectCount(
                Wrappers.<Goods>lambdaQuery()
                        .eq(Goods::getCategoryId, categoryId)
                        .in(Goods::getStatus, Goods.STATUS_ON_SHELF, Goods.STATUS_ORDERED)
        );
        if (cnt != null && cnt > 0) {
            throw new ServiceException(ResultCode.FAILED_CATEGORY_HAS_ACTIVE_GOODS);
        }
        if (goodsCategoryMapper.deleteById(categoryId) <= 0) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sort(GoodsCategorySortDTO dto) {
        for (GoodsCategorySortItemDTO item : dto.getItems()) {
            GoodsCategory c = goodsCategoryMapper.selectById(item.getCategoryId());
            if (c == null) {
                throw new ServiceException(ResultCode.FAILED_NOT_EXISTS);
            }
            c.setSort(item.getSort());
            if (goodsCategoryMapper.updateById(c) <= 0) {
                throw new ServiceException(ResultCode.ERROR);
            }
        }
    }
}

package com.zxj.trade.service.category;

import com.zxj.trade.domain.category.dto.GoodsCategoryAddDTO;
import com.zxj.trade.domain.category.dto.GoodsCategoryEditDTO;
import com.zxj.trade.domain.category.dto.GoodsCategorySortDTO;
import com.zxj.trade.domain.category.vo.GoodsCategoryVO;

import java.util.List;

public interface IGoodsCategoryService {

    List<GoodsCategoryVO> listAll();

    void add(GoodsCategoryAddDTO dto);

    void edit(GoodsCategoryEditDTO dto);

    void delete(Long categoryId);

    void sort(GoodsCategorySortDTO dto);
}

package com.zxj.trade.service.category;

import com.zxj.api.trade.dto.GoodsCategoryAddDTO;
import com.zxj.api.trade.dto.GoodsCategoryEditDTO;
import com.zxj.api.trade.dto.GoodsCategorySortDTO;
import com.zxj.api.trade.vo.GoodsCategoryVO;

import java.util.List;

public interface IGoodsCategoryService {

    List<GoodsCategoryVO> listAll();

    void add(GoodsCategoryAddDTO dto);

    void edit(GoodsCategoryEditDTO dto);

    void delete(Long categoryId);

    void sort(GoodsCategorySortDTO dto);
}

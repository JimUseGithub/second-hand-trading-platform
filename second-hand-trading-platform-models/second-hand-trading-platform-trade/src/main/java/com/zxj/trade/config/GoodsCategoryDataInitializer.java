package com.zxj.trade.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.zxj.trade.domain.category.entity.GoodsCategory;
import com.zxj.trade.mapper.category.GoodsCategoryMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 初始化固定 7 个一级分类（表为空时插入）。
 */
@Component
@Order(100)
@RequiredArgsConstructor
@Slf4j
public class GoodsCategoryDataInitializer implements ApplicationRunner {

    private final GoodsCategoryMapper goodsCategoryMapper;

    private static final List<Seed> SEEDS = List.of(
            new Seed("教材教辅", 1),
            new Seed("数码3C", 2),
            new Seed("生活用品", 3),
            new Seed("服饰鞋包", 4),
            new Seed("运动户外", 5),
            new Seed("交通工具", 6),
            new Seed("其他闲置", 7)
    );

    @Override
    public void run(ApplicationArguments args) {
        Long cnt = goodsCategoryMapper.selectCount(Wrappers.emptyWrapper());
        if (cnt != null && cnt > 0) {
            return;
        }
        log.info("tb_goods_category 为空，写入默认 7 个分类");
        for (Seed s : SEEDS) {
            GoodsCategory c = new GoodsCategory();
            c.setName(s.name);
            c.setSort(s.sort);
            goodsCategoryMapper.insert(c);
        }
    }

    private record Seed(String name, int sort) {
    }
}

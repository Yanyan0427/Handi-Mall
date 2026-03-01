package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Carousel;
import com.example.springboot.entity.Goods;
import com.example.springboot.mapper.CarouselMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.service.ICarouselService;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * 轮播图服务实现类
 * 实现了ICarouselService接口，提供轮播图的增删改查等业务逻辑
 */

@Service
public class CarouselServiceImpl implements ICarouselService {

    /**
     * 轮播图数据访问层，用于操作数据库中的轮播表
     */
    @Autowired
    private CarouselMapper carouselMapper;

    /**
     * 商品数据访问层，用于查询商品信息
     */
    @Autowired
    private GoodsMapper goodsMapper;
    /**
     * 保存轮播图信息
     * @param carousel 轮播图实体对象
     */
    @Override
    public void save(Carousel carousel) {
        carouselMapper.insert(carousel);
    }

    /**
     * 更新轮播图信息
     * @param carousel 轮播图实体对象
     */
    @Override
    public void update(Carousel carousel) {
        carouselMapper.updateById(carousel);
    }

    /**
     * 根据ID删除轮播图
     * @param id 轮播图ID
     */
    @Override
    public void remove(Integer id) {
        carouselMapper.deleteById(id);
    }

    /**
     * 查询所有轮播图
     * @return 轮播图列表
     */
    @Override
    public List<Carousel> selectAll() {
        return carouselMapper.selectList(null);
    }

    /**
     * 根据ID查询轮播图
     * @param id 轮播图ID
     * @return 轮播图实体对象
     */
    @Override
    public Carousel selectById(Integer id) {
        return carouselMapper.selectById(id);
    }
    /**
     * 分页查询轮播图，支持按名称模糊查询
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @param name 轮播图名称（模糊查询条件）
     * @return 分页结果，包含轮播图列表及分页信息
     */

    @Override
        // 创建分页对象
    public IPage<Carousel> selectPage(Integer pageNum, Integer pageSize, String name) {
        Page<Carousel> page = new Page<>(pageNum, pageSize);
        // 创建查询条件构造器，添加名称模糊查询条件

        LambdaQueryWrapper<Carousel> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Carousel::getName, name);
        // 执行分页查询

        // 为每个轮播图设置商品名称
        Page<Carousel> carouselPage = carouselMapper.selectPage(page, queryWrapper);
            // 根据商品ID查询商品信息
        carouselPage.getRecords().stream().forEach(carousel -> {
            // 设置商品名称，如果商品不存在则显示"未知商品"
            Goods goods = goodsMapper.selectById(carousel.getGoodsId());
            carousel.setGoodsName(Objects.nonNull(goods) ? goods.getName() : "未知商品");
        });
        return carouselPage;
    }
}

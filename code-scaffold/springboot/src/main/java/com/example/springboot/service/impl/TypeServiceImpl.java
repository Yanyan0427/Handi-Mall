package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Type;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.TypeMapper;
import com.example.springboot.service.ITypeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 类型服务实现类，实现ITypeService接口，提供类型相关的业务操作
 */
@Service
public class TypeServiceImpl implements ITypeService {

    /**
     * 类型数据访问层接口，用于与数据库交互
     */
    @Autowired
    private TypeMapper typeMapper;
    @Autowired
    private GoodsMapper goodsMapper;

    /**
     * 保存类型信息
     * @param type 要保存的类型对象
     */
    @Override
    //public void save(Type type) {
    //    typeMapper.insert(type);

    //}

    /**
     * 保存类型信息
     * @param type 要保存的类型对象
     */

    /**
     * 保存类型信息
     * @param type 要保存的类型对象
     * @return Result 操作结果
     */
    public Result save(Type type) {
        // 校验分类名称是否重复
        LambdaQueryWrapper<Type> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Type::getName, type.getName());
        Type existType = typeMapper.selectOne(wrapper);

        if (existType != null) {
            return Result.error("分类已存在，请勿重复添加");
        }

        typeMapper.insert(type);
        return Result.success();
    }


    /**
     * 更新类型信息
     * @param type 要更新的类型对象
     */
    @Override
    public void update(Type type) {
        typeMapper.updateById(type);
    }

    /**
     * 根据ID删除类型
     * @param id 要删除的类型ID
     */


    @Override
    //public void remove(Integer id) {
    //   typeMapper.deleteById(id);
    // }
    /**
     * 根据ID删除类型
     * @param id 要删除的类型ID
     * @return Result 操作结果
     */
    public Result remove(Integer id) {
        // 校验该分类下是否存在商品
        Long count = goodsMapper.selectCount(new LambdaQueryWrapper<Goods>().eq(Goods::getTypeId, id));
        if (count > 0) {
            return Result.error("该分类下存在商品，无法删除");
        }
        typeMapper.deleteById(id);
        return Result.success();
    }


    /**
     * 查询所有类型信息
     * @return 返回所有类型对象的列表
     */
    @Override
    public List<Type> selectAll() {
        return typeMapper.selectList(null);
    }
    /**
     * 查询所有类型信息
     * @return 返回所有类型对象的列表
     */
    @Override
    public List<Type> selectList(){
        return typeMapper.selectList(null);
    }

/**
 * 根据ID查询类型信息
 * @param id 类型ID
 * @return 返回查询到的类型对象
 */
    @Override
    public Type selectById(Integer id) {
    // 调用typeMapper的selectById方法，根据传入的id查询并返回类型对象
        return typeMapper.selectById(id);
    }

/**
 * 分页查询方法
 * @param pageNum 当前页码
 * @param pageSize 每页显示数量
 * @param name 查询条件（名称模糊查询）
 * @return 返回分页结果对象，包含分页信息和数据列表
 */
    @Override
    public IPage<Type> selectPage(Integer pageNum, Integer pageSize, String name) {
    // 创建分页对象，设置当前页码和每页显示数量
        Page<Type> page = new Page<>(pageNum, pageSize);

    // 创建条件构造器，设置模糊查询条件
        LambdaQueryWrapper<Type> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Type::getName,name);

    // 执行分页查询并返回结果
        return typeMapper.selectPage(page, queryWrapper);
    }
}
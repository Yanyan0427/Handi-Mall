package com.example.springboot.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Cart;

import java.util.List;

public interface ICartService extends IService<Cart> {
    boolean save(Cart cart);
    void update(Cart cart);
    void remove(Integer id);
    Cart selectById(Integer id);
    IPage<Cart> selectPage(Integer pageNum, Integer pageSize);
    void updateSelected(Integer id, Boolean selected);
    void settleSelected(List<Integer> cartIds);
}

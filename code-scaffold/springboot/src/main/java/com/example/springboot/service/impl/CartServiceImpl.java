package com.example.springboot.service.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Cart;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.Orders;
import com.example.springboot.entity.User;
import com.example.springboot.exception.ServiceException;
import com.example.springboot.mapper.CartMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.mapper.OrdersMapper;
import com.example.springboot.service.ICartService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Service
public class CartServiceImpl extends ServiceImpl<CartMapper, Cart> implements ICartService {

    @Autowired
    private CartMapper cartMapper;

    @Autowired
    private GoodsMapper goodsMapper;

    @Autowired
    private OrdersMapper ordersMapper;

    @Override
    public boolean save(Cart cart) {
        // 获取当前登录用户
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("用户未登录，请先登录");
        }

        // 检查商品是否存在
        Goods goods = goodsMapper.selectById(cart.getGoodsId());
        if (goods == null) {
            throw new ServiceException("商品不存在");
        }

        // 检查商品库存是否充足
        if (goods.getStore() < cart.getGoodsId()) {
            throw new ServiceException("商品库存不足");
        }

        // 检查购物车中是否已有该商品
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, currentUser.getId())
                .eq(Cart::getGoodsId, cart.getGoodsId());
        Cart existingCart = cartMapper.selectOne(queryWrapper);

        if (existingCart != null) {
            // 如果已存在，更新数量
            existingCart.setNums(existingCart.getNums() + cart.getNums());
            return cartMapper.updateById(existingCart) > 0;
        } else {
            // 如果不存在，新增购物车记录
            cart.setUserId(currentUser.getId());
            cart.setTime(DateUtil.now());  // 使用 Hutool 的 DateUtil.now() 获取当前时间
            return cartMapper.insert(cart) > 0;
        }
    }


    @Override
    public void update(Cart cart) {
        cartMapper.updateById(cart);
    }

    @Override
    public void remove(Integer id) {
        cartMapper.deleteById(id);
    }

    @Override
    public Cart selectById(Integer id) {
        Cart cart = cartMapper.selectById(id);
        if (cart != null) {
            cart.setGoods(goodsMapper.selectById(cart.getGoodsId()));
        }
        return cart;
    }

    @Override
    public IPage<Cart> selectPage(Integer pageNum, Integer pageSize) {
        // 获取当前登录用户
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("用户未登录，请先登录");
        }

        Page<Cart> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, currentUser.getId());

        IPage<Cart> cartPage = cartMapper.selectPage(page, queryWrapper);
        cartPage.getRecords().forEach(cart -> {
            cart.setGoods(goodsMapper.selectById(cart.getGoodsId()));
        });

        return cartPage;
    }

    @Override
    public void updateSelected(Integer id, Boolean selected) {

    }

    @Override
    @Transactional
    public void settleSelected(List<Integer> cartIds) {
        // 获取当前登录用户
        User currentUser = TokenUtils.getCurrentUser();
        if (currentUser == null) {
            throw new ServiceException("用户未登录，请先登录");
        }

        // 查询选中的购物车记录
        List<Cart> carts = cartMapper.selectBatchIds(cartIds);
        if (carts == null || carts.isEmpty()) {
            throw new ServiceException("购物车中没有选中的商品");
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmsss");

        // 遍历购物车，为每个商品创建订单
        for (Cart cart : carts) {
            // 检查商品是否存在
            Goods goods = goodsMapper.selectById(cart.getGoodsId());
            if (goods == null) {
                throw new ServiceException("商品不存在");
            }

            // 检查商品库存是否充足
            if (goods.getStore() < cart.getGoodsId()) {
                throw new ServiceException("商品库存不足");
            }

            // 创建订单
            Orders order = new Orders();
            order.setName(goods.getName());
            order.setGoodsId(cart.getGoodsId());
            order.setPrice(goods.getPrice() * cart.getGoodsId());
            order.setNums(cart.getGoodsId());
            order.setUserId(currentUser.getId());
            order.setUserName(currentUser.getName());
            order.setUserPhone(currentUser.getPhone());
            order.setUserAddress(currentUser.getAddress());
            order.setOrderNo(sdf.format(new Date()));
            order.setTime(DateUtil.now());
            order.setState("待付款");

            // 保存订单
            ordersMapper.insert(order);

            // 更新商品库存和销量
            goods.setStore(goods.getStore() - cart.getGoodsId());
            goods.setSales((goods.getSales() == null ? 0 : goods.getSales()) + cart.getGoodsId());
            goodsMapper.updateById(goods);
        }

        // 删除已结算的购物车记录
        cartMapper.deleteBatchIds(cartIds);
    }
}

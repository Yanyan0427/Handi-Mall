package com.example.springboot.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.Comment;

import java.util.List;

public interface ICommentService extends IService<Comment> {
    Page<Comment> page(Page<Comment> page, LambdaQueryWrapper<Comment> wrapper);
    List<Comment> selectByGoodsId(Integer goodsId);
    Comment add(Comment comment);
    void update(Comment comment);
    void delete(Integer id);
}

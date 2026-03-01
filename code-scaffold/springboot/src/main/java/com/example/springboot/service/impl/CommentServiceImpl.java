package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.Comment;
import com.example.springboot.entity.CommentReply;
import com.example.springboot.entity.Goods;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.CommentMapper;
import com.example.springboot.mapper.GoodsMapper;
import com.example.springboot.service.ICommentReplyService;
import com.example.springboot.service.ICommentService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements ICommentService {

    @Autowired
    private ICommentReplyService commentReplyService;
    @Autowired
    private GoodsMapper goodsMapper;


    @Override
    public Page<Comment> page(Page<Comment> page, LambdaQueryWrapper<Comment> wrapper) {
        User currentUser = TokenUtils.getCurrentUser();

        // 如果是商家，只查询自己店铺商品的评价
        if ("BUSINESS".equals(currentUser.getRole())) {
            // 获取商家所有商品ID
            List<Goods> goodsList = goodsMapper.selectList(
                    new LambdaQueryWrapper<Goods>().eq(Goods::getUserId, currentUser.getId())
            );
            List<Integer> goodsIds = goodsList.stream().map(Goods::getId).collect(Collectors.toList());

            // 如果没有商品，返回空结果
            if (goodsIds.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize());
            }

            // 添加商品ID过滤条件
            wrapper.in(Comment::getGoodsId, goodsIds);
        }

        Page<Comment> resultPage = baseMapper.selectPageWithGoodsName(page);

        // 为管理员和商家加载回复数据
        if ("ADMIN".equals(currentUser.getRole()) || "BUSINESS".equals(currentUser.getRole())) {
            for (Comment comment : resultPage.getRecords()) {
                List<CommentReply> replies = commentReplyService.list(
                        new LambdaQueryWrapper<CommentReply>().eq(CommentReply::getCommentId, comment.getId())
                );
                comment.setReplies(replies);
            }
        }

        return resultPage;
    }


    @Override
    public List<Comment> selectByGoodsId(Integer goodsId) {
        List<Comment> comments = baseMapper.selectByGoodsIdWithReplies(goodsId);
        // 处理回复数据
        for (Comment comment : comments) {
            List<CommentReply> replies = commentReplyService.list(
                    new LambdaQueryWrapper<CommentReply>().eq(CommentReply::getCommentId, comment.getId())
            );
            comment.setReplies(replies);
        }
        return comments;
    }



    @Override
    @Transactional
    public Comment add(Comment comment) {
        User currentUser = TokenUtils.getCurrentUser();
        comment.setUserId(currentUser.getId());
        comment.setUserName(currentUser.getName());
        comment.setUserAvatar(currentUser.getAvatar());
        comment.setTime(LocalDateTime.now());
        baseMapper.insert(comment);
        return comment;
    }

    @Override
    public void update(Comment comment) {
        User currentUser = TokenUtils.getCurrentUser();
        Comment dbComment = baseMapper.selectById(comment.getId());

        // 验证权限：只有评价者本人可以修改
        if (!dbComment.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权修改此评价");
        }

        baseMapper.updateById(comment);
    }

    @Override
    public void delete(Integer id) {
        User currentUser = TokenUtils.getCurrentUser();
        Comment comment = baseMapper.selectById(id);

        // 管理员可以删除所有评价，评价者本人可以删除自己的评价
        // 商家不能删除评价，只能回复
        if (!"ADMIN".equals(currentUser.getRole()) && 
            !"BUSINESS".equals(currentUser.getRole()) && 
            !comment.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权删除此评价");
        }

        // 商家不能删除评价
        if ("BUSINESS".equals(currentUser.getRole())) {
            throw new RuntimeException("商家不能删除评价，只能回复");
        }

        // 删除评价及其所有回复
        commentReplyService.remove(
                new LambdaQueryWrapper<CommentReply>().eq(CommentReply::getCommentId, id)
        );
        baseMapper.deleteById(id);
    }
}

package com.example.springboot.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.springboot.entity.CommentReply;
import com.example.springboot.entity.User;
import com.example.springboot.mapper.CommentReplyMapper;
import com.example.springboot.service.ICommentReplyService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class CommentReplyServiceImpl extends ServiceImpl<CommentReplyMapper, CommentReply> implements ICommentReplyService {

    @Override
    public CommentReply add(CommentReply reply) {
        User currentUser = TokenUtils.getCurrentUser();
        reply.setUserId(currentUser.getId());
        reply.setUserName(currentUser.getName());
        reply.setUserRole(currentUser.getRole());
        reply.setTime(LocalDateTime.now());
        baseMapper.insert(reply);
        return reply;
    }

    @Override
    public void update(CommentReply reply) {
        User currentUser = TokenUtils.getCurrentUser();
        CommentReply dbReply = baseMapper.selectById(reply.getId());

        // 验证权限：只有回复者本人可以修改
        if (!dbReply.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权修改此回复");
        }

        baseMapper.updateById(reply);
    }

    @Override
    public void delete(Integer id) {
        User currentUser = TokenUtils.getCurrentUser();
        CommentReply reply = baseMapper.selectById(id);

        // 管理员可以删除所有回复，普通用户只能删除自己的回复
        if (!"ADMIN".equals(currentUser.getRole()) && !reply.getUserId().equals(currentUser.getId())) {
            throw new RuntimeException("无权删除此回复");
        }

        baseMapper.deleteById(id);
    }
}
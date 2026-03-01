package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.springboot.common.Result;
import com.example.springboot.entity.CommentReply;
import com.example.springboot.entity.User;
import com.example.springboot.service.ICommentReplyService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/commentReply")
public class CommentReplyController {

    @Autowired
    private ICommentReplyService commentReplyService;

    @PostMapping("/add")
    public Result add(@RequestBody CommentReply commentReply) {
        User currentUser = TokenUtils.getCurrentUser();

        // 检查是否已经回复过
        LambdaQueryWrapper<CommentReply> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommentReply::getCommentId, commentReply.getCommentId())
                .eq(CommentReply::getUserId, currentUser.getId());

        if (commentReplyService.count(wrapper) > 0) {
            return Result.error("您已经回复过该评价，请使用修改功能");
        }

        commentReply.setUserId(currentUser.getId());
        commentReply.setUserName(currentUser.getName());
        commentReply.setUserRole(currentUser.getRole());  // 设置用户角色
        commentReply.setTime(LocalDateTime.now());

        commentReplyService.save(commentReply);
        return Result.success();
    }

    @PutMapping("/update")
    public Result update(@RequestBody CommentReply reply) {
        commentReplyService.update(reply);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        commentReplyService.delete(id);
        return Result.success();
    }
}

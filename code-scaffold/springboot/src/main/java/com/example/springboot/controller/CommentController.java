package com.example.springboot.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.common.Result;
import com.example.springboot.entity.Comment;
import com.example.springboot.entity.User;
import com.example.springboot.service.ICommentService;
import com.example.springboot.utils.TokenUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private ICommentService commentService;

    @GetMapping("/page")
    public Result page(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       String goodsName,
                       String userName) {
        Page<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();

        // 添加商品名称模糊查询
        if (goodsName != null && !goodsName.isEmpty()) {
            wrapper.like(Comment::getGoodsName, goodsName);
        }

        // 添加用户名模糊查询
        if (userName != null && !userName.isEmpty()) {
            wrapper.like(Comment::getUserName, userName);
        }

        return Result.success(commentService.page(page, wrapper));
    }

    @GetMapping("/goods/{goodsId}")
    public Result getByGoodsId(@PathVariable Integer goodsId) {
        List<Comment> list = commentService.selectByGoodsId(goodsId);
        return Result.success(list);
    }

    @PostMapping("/add")
    public Result add(@RequestBody Comment comment) {
        Comment newComment = commentService.add(comment);
        return Result.success(newComment);
    }

    @PutMapping("/update")
    public Result update(@RequestBody Comment comment) {
        commentService.update(comment);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Integer id) {
        commentService.delete(id);
        return Result.success();
    }
}

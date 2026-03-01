// ICommentReplyService.java
package com.example.springboot.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.springboot.entity.CommentReply;

public interface ICommentReplyService extends IService<CommentReply> {
    CommentReply add(CommentReply reply);
    void update(CommentReply reply);
/**
 * 删除指定ID的记录
 * 该方法用于根据提供的ID值删除对应的记录
 *
 * @param id 要删除记录的ID值，使用Integer类型包装类
 */
    void delete(Integer id);
}
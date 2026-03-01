package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String content;
    private Integer score;
    private Integer goodsId;
    private String goodsName; // 新增商品名称字段
    private Integer userId;
    private String userName;
    private String userAvatar;
    private Integer orderId;
    private LocalDateTime time;

    @TableField(exist = false)
    private List<CommentReply> replies; // 回复列表
}

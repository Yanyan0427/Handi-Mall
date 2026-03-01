package com.example.springboot.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.springboot.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT c.*, g.name as goods_name " +
            "FROM comment c " +
            "LEFT JOIN goods g ON c.goods_id = g.id " +
            "ORDER BY c.time DESC")
    Page<Comment> selectPageWithGoodsName(Page<Comment> page);

    @Select("SELECT c.*, cr.id as reply_id, cr.content as reply_content, cr.user_id as reply_user_id, " +
            "cr.user_name as reply_user_name, cr.user_role as reply_user_role, cr.time as reply_time " +
            "FROM comment c " +
            "LEFT JOIN comment_reply cr ON c.id = cr.comment_id " +
            "WHERE c.goods_id = #{goodsId} " +
            "ORDER BY c.time DESC, cr.time ASC")
    List<Comment> selectByGoodsIdWithReplies(Integer goodsId);
}

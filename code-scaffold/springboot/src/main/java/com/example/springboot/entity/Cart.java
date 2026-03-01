package com.example.springboot.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("cart")
public class Cart {
    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Integer goodsId;

    private Integer nums;  // 商品数量

    private Boolean selected;  // 是否选中

    private String time;  // 修改为String类型


    @TableField(exist = false)
    private Goods goods;  // 关联商品信息

    @TableField(exist = false)
    private String goodsName;  // 商品名称冗余字段
}

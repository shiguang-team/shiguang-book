package com.shiguang.book.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("book_want")
public class WantBook {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String category;

    private BigDecimal maxPrice;

    private String dept;

    private String description;

    private Long buyerId;

    /** 1 求购中 0 已求到 */
    private Integer status;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @TableField(exist = false)
    private String buyerNickname;
}
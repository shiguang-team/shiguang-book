package com.shiguang.book.entity;

import com.baomidou.mybatisplus.annotation.FieldStrategy;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("book")
public class Book {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    /** 分类：教材 / 考研 / 课外 / 其他 */
    private String category;

    /** 成色 1-10（10 成新） */
    private Integer conditionLevel;

    private BigDecimal price;

@TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String description;

    /** 首图相对地址，如 /files/xxx.jpg */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String cover;

    /** 多图封面地址，英文逗号分隔（最多5张） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String images;

    /** ISBN 编号（10或13位） */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String isbn;

    /** 作者 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String author;

    private Long sellerId;

    /** 1 在售 0 已下架 */
    private Integer status;

    /** 下架原因 */
    @TableField(updateStrategy = FieldStrategy.ALWAYS)
    private String offShelfReason;

    @TableLogic
    private Integer deleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    /** 非表字段：详情/列表里回填卖家昵称 */
    @TableField(exist = false)
    private String sellerNickname;

    @TableField(exist = false)
    private String sellerDept;

    /** 非表字段：被收藏人次聚合（#46） */
    @TableField(exist = false)
    private Long favoriteCount;
}

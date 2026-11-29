package com.shiguang.book.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class WantBookDTO {

    @NotBlank(message = "求购书名不能为空")
    @Size(max = 60, message = "书名最多 60 个字")
    private String title;

    @NotBlank(message = "请选择分类")
    private String category;

    @NotNull(message = "心理最高价不能为空")
    @DecimalMin(value = "0.01", message = "价格不能低于 0.01 元")
    @DecimalMax(value = "99999", message = "价格不能高于 99999 元")
    private BigDecimal maxPrice;

    @Size(max = 30, message = "院系最多 30 个字")
    private String dept;

    @Size(max = 300, message = "说明最多 300 个字")
    private String description;
}
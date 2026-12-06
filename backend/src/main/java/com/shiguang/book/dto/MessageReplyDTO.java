package com.shiguang.book.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MessageReplyDTO {

    @NotNull(message = "书籍 id 不能为空")
    private Long bookId;

    @NotNull(message = "回复对象不能为空")
    private Long receiverId;

    @NotBlank(message = "回复内容不能为空")
    @Size(max = 200, message = "回复最多 200 个字")
    private String content;
}
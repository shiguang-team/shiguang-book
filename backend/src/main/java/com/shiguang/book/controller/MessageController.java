package com.shiguang.book.controller;

import com.shiguang.book.common.CurrentUser;
import com.shiguang.book.common.Result;
import com.shiguang.book.dto.MessageDTO;
import com.shiguang.book.dto.MessageReplyDTO;
import com.shiguang.book.entity.Message;
import com.shiguang.book.service.MessageService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @GetMapping
    public Result<List<Message>> listByBook(@RequestParam Long bookId) {
        return Result.ok(messageService.listByBook(bookId));
    }

    @PostMapping
    public Result<Message> create(HttpServletRequest request, @Valid @RequestBody MessageDTO dto) {
        return Result.ok(messageService.create(CurrentUser.get(request), dto));
    }

    /** 书主快捷回复买家留言（#38） */
    @PostMapping("/reply")
    public Result<Message> reply(HttpServletRequest request, @Valid @RequestBody MessageReplyDTO dto) {
        return Result.ok(messageService.reply(CurrentUser.get(request), dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        messageService.delete(CurrentUser.get(request), id);
        return Result.ok();
    }

    /** 清理指定会话消息（#48） */
    @DeleteMapping("/conversations")
    public Result<Map<String, Long>> deleteConversation(HttpServletRequest request,
                                                        @RequestParam Long bookId,
                                                        @RequestParam Long peerId) {
        long deleted = messageService.deleteConversation(CurrentUser.get(request), bookId, peerId);
        return Result.ok(Map.of("deleted", deleted));
    }

    @GetMapping("/received")
    public Result<List<Message>> received(HttpServletRequest request) {
        return Result.ok(messageService.received(CurrentUser.get(request)));
    }

    /** 获取当前用户参与的所有消息，用于会话聚合展示（#38） */
    @GetMapping("/conversations")
    public Result<List<Message>> conversations(HttpServletRequest request) {
        return Result.ok(messageService.conversations(CurrentUser.get(request)));
    }

    @GetMapping("/unread-count")
    public Result<Map<String, Long>> unreadCount(HttpServletRequest request) {
        long count = messageService.unreadCount(CurrentUser.get(request));
        return Result.ok(Map.of("unreadCount", count));
    }

    @PutMapping("/read-all")
    public Result<Void> readAll(HttpServletRequest request) {
        messageService.markAllRead(CurrentUser.get(request));
        return Result.ok();
    }

    /** 按会话维度标记为已读（#43） */
    @PutMapping("/conversations/read")
    public Result<Map<String, Long>> markConversationRead(HttpServletRequest request,
                                                          @RequestParam Long bookId,
                                                          @RequestParam Long peerId) {
        long updated = messageService.markConversationRead(CurrentUser.get(request), bookId, peerId);
        return Result.ok(Map.of("updated", updated));
    }
}

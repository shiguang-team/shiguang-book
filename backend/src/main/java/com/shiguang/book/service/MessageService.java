package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.MessageDTO;
import com.shiguang.book.dto.MessageReplyDTO;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.Message;
import com.shiguang.book.entity.User;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.MessageMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.websocket.MessageWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageMapper messageMapper;
    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    @Autowired(required = false)
    private MessageWebSocketHandler messageWebSocketHandler;

    /** 某本书下的留言（公开，未登录也能看） */
    public List<Message> listByBook(Long bookId) {
        List<Message> list = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getBookId, bookId)
                .orderByDesc(Message::getCreatedAt));
        fillMeta(list);
        return list;
    }

    public Message create(Long uid, MessageDTO dto) {
        Book book = bookMapper.selectById(dto.getBookId());
        if (book == null) {
            throw new BizException(404, "书籍不存在");
        }
        if (book.getStatus() != null && book.getStatus() == 0) {
            throw new BizException(409, "该书籍已下架，无法留言");
        }
        if (Objects.equals(book.getSellerId(), uid)) {
            throw new BizException(400, "不能给自己的书留言");
        }

        Message m = new Message();
        m.setBookId(dto.getBookId());
        m.setSenderId(uid);
        m.setReceiverId(book.getSellerId());
        m.setContent(dto.getContent().trim());
        m.setIsRead(0);
        m.setDeleted(0);
        m.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(m);

        fillMeta(Collections.singletonList(m));
        m.setBookTitle(book.getTitle());
        m.setBookStatus(book.getStatus());

        if (messageWebSocketHandler != null) {
            long unread = unreadCount(book.getSellerId());
            messageWebSocketHandler.pushUnreadUpdate(book.getSellerId(), unread, m.getContent());
        }
        return m;
    }

    /** 书主在个人中心针对买家留言进行快捷回复（#38） */
    public Message reply(Long uid, MessageReplyDTO dto) {
        Book book = bookMapper.selectById(dto.getBookId());
        if (book == null) {
            throw new BizException(404, "书籍不存在");
        }
        if (book.getStatus() != null && book.getStatus() == 0) {
            throw new BizException(409, "该书籍已下架，无法回复");
        }
        if (!Objects.equals(book.getSellerId(), uid)) {
            throw new BizException(403, "仅书主可使用快捷回复");
        }
        if (Objects.equals(dto.getReceiverId(), uid)) {
            throw new BizException(400, "不能给自己回复");
        }
        User receiver = userMapper.selectById(dto.getReceiverId());
        if (receiver == null) {
            throw new BizException(404, "回复对象不存在");
        }

        Message m = new Message();
        m.setBookId(dto.getBookId());
        m.setSenderId(uid);
        m.setReceiverId(dto.getReceiverId());
        m.setContent(dto.getContent().trim());
        m.setIsRead(0);
        m.setDeleted(0);
        m.setCreatedAt(LocalDateTime.now());
        messageMapper.insert(m);

        fillMeta(Collections.singletonList(m));
        m.setBookTitle(book.getTitle());
        m.setBookStatus(book.getStatus());

        if (messageWebSocketHandler != null) {
            long unread = unreadCount(dto.getReceiverId());
            messageWebSocketHandler.pushUnreadUpdate(dto.getReceiverId(), unread, m.getContent());
        }
        return m;
    }

    public void delete(Long uid, Long id) {
        Message m = messageMapper.selectById(id);
        if (m == null) {
            throw new BizException(404, "留言不存在");
        }
        if (!Objects.equals(m.getSenderId(), uid)) {
            throw new BizException(403, "只能删除自己发的留言");
        }
        messageMapper.deleteById(id);
    }

    /** 清理当前用户与指定对端在某本书下的会话记录（#48） */
    public long deleteConversation(Long uid, Long bookId, Long peerId) {
        if (bookId == null || peerId == null) {
            throw new BizException(400, "书籍 id 和会话对端 id 不能为空");
        }
        int deleted = messageMapper.delete(new LambdaQueryWrapper<Message>()
                .eq(Message::getBookId, bookId)
                .and(w -> w.and(a -> a.eq(Message::getSenderId, uid).eq(Message::getReceiverId, peerId))
                        .or(b -> b.eq(Message::getSenderId, peerId).eq(Message::getReceiverId, uid))));
        if (messageWebSocketHandler != null) {
            messageWebSocketHandler.pushUnreadUpdate(uid, unreadCount(uid), null);
        }
        return deleted;
    }

    /** 我收到的留言（个人中心） */
    public List<Message> received(Long uid) {
        List<Message> list = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, uid)
                .orderByDesc(Message::getCreatedAt));
        fillMeta(list);
        return list;
    }

    /** 当前用户参与的所有留言（收件 + 快捷回复），用于个人中心会话聚合（#38） */
    public List<Message> conversations(Long uid) {
        List<Message> list = messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .and(w -> w.eq(Message::getReceiverId, uid).or().eq(Message::getSenderId, uid))
                .orderByAsc(Message::getCreatedAt));
        fillMeta(list);
        return list;
    }

    /** 统计当前用户的未读留言数 */
    public long unreadCount(Long uid) {
        Long cnt = messageMapper.selectCount(new LambdaQueryWrapper<Message>()
                .eq(Message::getReceiverId, uid)
                .eq(Message::getIsRead, 0));
        return cnt == null ? 0L : cnt;
    }

    /** 将当前用户收到的未读留言全部标为已读 */
    public void markAllRead(Long uid) {
        messageMapper.update(null, new LambdaUpdateWrapper<Message>()
                .eq(Message::getReceiverId, uid)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));
        if (messageWebSocketHandler != null) {
            messageWebSocketHandler.pushUnreadUpdate(uid, 0L, null);
        }
    }

    /** 将当前用户与指定对端在某本书下的未读留言标为已读（#43） */
    public long markConversationRead(Long uid, Long bookId, Long peerId) {
        if (bookId == null || peerId == null) {
            throw new BizException(400, "书籍 id 和会话对端 id 不能为空");
        }
        int updated = messageMapper.update(null, new LambdaUpdateWrapper<Message>()
                .eq(Message::getReceiverId, uid)
                .eq(Message::getSenderId, peerId)
                .eq(Message::getBookId, bookId)
                .eq(Message::getIsRead, 0)
                .set(Message::getIsRead, 1));
        if (messageWebSocketHandler != null) {
            messageWebSocketHandler.pushUnreadUpdate(uid, unreadCount(uid), null);
        }
        return updated;
    }

    private void fillMeta(List<Message> list) {
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> userIds = new HashSet<>();
        Set<Long> bookIds = new HashSet<>();
        for (Message m : list) {
            if (m.getSenderId() != null) userIds.add(m.getSenderId());
            if (m.getReceiverId() != null) userIds.add(m.getReceiverId());
            if (m.getBookId() != null) bookIds.add(m.getBookId());
        }

        Map<Long, User> userMap = new HashMap<>();
        if (!userIds.isEmpty()) {
            List<User> users = userMapper.selectBatchIds(userIds);
            if (users != null) {
                for (User u : users) {
                    userMap.put(u.getId(), u);
                }
            }
        }

        Map<Long, Book> bookMap = new HashMap<>();
        if (!bookIds.isEmpty()) {
            List<Book> books = bookMapper.selectBatchIds(bookIds);
            if (books != null) {
                for (Book b : books) {
                    bookMap.put(b.getId(), b);
                }
            }
        }

        for (Message m : list) {
            User sender = userMap.get(m.getSenderId());
            if (sender != null) {
                m.setSenderNickname(sender.getNickname());
            }
            User receiver = userMap.get(m.getReceiverId());
            if (receiver != null) {
                m.setReceiverNickname(receiver.getNickname());
            }
            Book book = bookMap.get(m.getBookId());
            if (book != null) {
                m.setBookTitle(book.getTitle());
                m.setBookStatus(book.getStatus());
            } else if (m.getBookId() != null) {
                m.setBookStatus(-1);
            }
        }
    }
}

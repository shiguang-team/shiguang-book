package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.shiguang.book.common.BizException;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.Message;
import com.shiguang.book.entity.User;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.MessageMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.websocket.MessageWebSocketHandler;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageGammaServiceTest {

    @Mock
    private MessageMapper messageMapper;

    @Mock
    private BookMapper bookMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MessageWebSocketHandler messageWebSocketHandler;

    @InjectMocks
    private MessageService messageService;

    @BeforeAll
    static void initMybatisCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Message.class);
        TableInfoHelper.initTableInfo(assistant, Book.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @BeforeEach
    void injectOptionalWsHandler() {
        ReflectionTestUtils.setField(messageService, "messageWebSocketHandler", messageWebSocketHandler);
    }

    @Test
    void testFillMetaPopulatesBookStatusForOnShelfAndOffShelfBooks() {
        Message m1 = new Message();
        m1.setId(1L);
        m1.setBookId(10L);
        m1.setSenderId(2L);

        Message m2 = new Message();
        m2.setId(2L);
        m2.setBookId(20L);
        m2.setSenderId(2L);

        Book b1 = new Book();
        b1.setId(10L);
        b1.setTitle("高数上册");
        b1.setStatus(1);

        Book b2 = new Book();
        b2.setId(20L);
        b2.setTitle("编译原理");
        b2.setStatus(0);

        User buyer = new User();
        buyer.setId(2L);
        buyer.setNickname("买家小李");

        when(messageMapper.selectList(any())).thenReturn(List.of(m1, m2));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(buyer));
        when(bookMapper.selectBatchIds(any())).thenReturn(List.of(b1, b2));

        List<Message> res = messageService.conversations(1L);
        assertEquals(2, res.size());
        assertEquals(1, res.get(0).getBookStatus());
        assertEquals(0, res.get(1).getBookStatus());
    }

    @Test
    void testFillMetaHandlesDeletedBookSafely() {
        Message m = new Message();
        m.setId(3L);
        m.setBookId(999L);
        m.setSenderId(2L);

        User buyer = new User();
        buyer.setId(2L);
        buyer.setNickname("买家小李");

        when(messageMapper.selectList(any())).thenReturn(List.of(m));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(buyer));
        when(bookMapper.selectBatchIds(any())).thenReturn(Collections.emptyList());

        List<Message> res = messageService.conversations(1L);
        assertEquals(-1, res.get(0).getBookStatus());
        assertNull(res.get(0).getBookTitle());
    }

    @Test
    void testMarkConversationReadUpdatesOnlyTargetThreadAndPushesWs() {
        when(messageMapper.update(isNull(), any())).thenReturn(2);
        when(messageMapper.selectCount(any())).thenReturn(1L);

        long updated = messageService.markConversationRead(1L, 10L, 2L);
        assertEquals(2L, updated);
        verify(messageMapper).update(isNull(), any());
        verify(messageWebSocketHandler).pushUnreadUpdate(1L, 1L, null);
    }

    @Test
    void testMarkConversationReadRejectsNullParamsWith400() {
        assertEquals(400, assertThrows(BizException.class,
                () -> messageService.markConversationRead(1L, null, 2L)).getCode());
        assertEquals(400, assertThrows(BizException.class,
                () -> messageService.markConversationRead(1L, 10L, null)).getCode());
        verify(messageMapper, never()).update(any(), any());
    }
}

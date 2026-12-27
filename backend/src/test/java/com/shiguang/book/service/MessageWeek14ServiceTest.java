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
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class MessageWeek14ServiceTest {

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

    @Test
    void testDeleteConversationDeletesThreadAndPushesWsUnread() {
        ReflectionTestUtils.setField(messageService, "messageWebSocketHandler", messageWebSocketHandler);
        when(messageMapper.delete(any())).thenReturn(4);
        when(messageMapper.selectCount(any())).thenReturn(1L);

        long deleted = messageService.deleteConversation(1L, 10L, 2L);
        assertEquals(4L, deleted);
        verify(messageMapper).delete(any());
        verify(messageWebSocketHandler).pushUnreadUpdate(1L, 1L, null);
    }

    @Test
    void testDeleteConversationRejectsNullParamsWith400() {
        assertEquals(400, assertThrows(BizException.class,
                () -> messageService.deleteConversation(1L, null, 2L)).getCode());
        assertEquals(400, assertThrows(BizException.class,
                () -> messageService.deleteConversation(1L, 10L, null)).getCode());
        verify(messageMapper, never()).delete(any());
    }

    @Test
    void testDeleteConversationWorksWithoutWsHandler() {
        ReflectionTestUtils.setField(messageService, "messageWebSocketHandler", null);
        when(messageMapper.delete(any())).thenReturn(2);
        assertEquals(2L, messageService.deleteConversation(1L, 10L, 2L));
    }
}

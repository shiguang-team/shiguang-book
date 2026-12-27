package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.Message;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.MessageMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class StatsServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private WantBookMapper wantBookMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private MessageMapper messageMapper;

    @InjectMocks
    private StatsService statsService;

    @BeforeAll
    static void initMybatisCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Book.class);
        TableInfoHelper.initTableInfo(assistant, WantBook.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
        TableInfoHelper.initTableInfo(assistant, Message.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testOverviewAggregatesCountsAndRanksActiveDepts() {
        when(bookMapper.selectCount(any())).thenReturn(11L);
        when(bookMapper.selectCount(isNull())).thenReturn(12L);
        when(wantBookMapper.selectCount(any())).thenReturn(2L, 1L);
        when(messageMapper.selectCount(isNull())).thenReturn(9L);

        Book b1 = new Book();
        b1.setSellerId(1L);
        Book b2 = new Book();
        b2.setSellerId(1L);
        Book b3 = new Book();
        b3.setSellerId(2L);
        when(bookMapper.selectList(any())).thenReturn(List.of(b1, b2, b3));

        User u1 = new User();
        u1.setId(1L);
        u1.setDept("计算机学院");
        User u2 = new User();
        u2.setId(2L);
        u2.setDept("未填写");
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(u1, u2));

        WantBook w1 = new WantBook();
        w1.setDept("计算机学院");
        WantBook w2 = new WantBook();
        w2.setDept("软件学院");
        WantBook w3 = new WantBook();
        w3.setDept("全校通用");
        when(wantBookMapper.selectList(any())).thenReturn(List.of(w1, w2, w3));

        Map<String, Object> overview = statsService.overview();
        assertEquals(11L, overview.get("onSaleBookCount"));
        assertEquals(12L, overview.get("totalBookCount"));
        assertEquals(2L, overview.get("openWantCount"));
        assertEquals(1L, overview.get("fulfilledWantCount"));
        assertEquals(9L, overview.get("totalMessageCount"));

        List<Map<String, Object>> depts = (List<Map<String, Object>>) overview.get("deptStats");
        assertEquals(2, depts.size());
        assertEquals("计算机学院", depts.get(0).get("dept"));
        assertEquals(3L, depts.get(0).get("activityScore"));
        assertEquals("软件学院", depts.get(1).get("dept"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void testOverviewHandlesEmptyDatabaseSafely() {
        when(bookMapper.selectCount(any())).thenReturn(null);
        when(bookMapper.selectCount(isNull())).thenReturn(0L);
        when(wantBookMapper.selectCount(any())).thenReturn(0L);
        when(messageMapper.selectCount(isNull())).thenReturn(null);
        when(bookMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(wantBookMapper.selectList(any())).thenReturn(Collections.emptyList());

        Map<String, Object> overview = statsService.overview();
        assertEquals(0L, overview.get("onSaleBookCount"));
        assertEquals(0L, overview.get("totalMessageCount"));
        assertTrue(((List<?>) overview.get("deptStats")).isEmpty());
    }
}

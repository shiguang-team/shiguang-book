package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WantMatchAlertGammaTest {

    @Mock
    private WantBookMapper wantBookMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private BookMapper bookMapper;

    @InjectMocks
    private WantBookService wantBookService;

    @BeforeAll
    static void initMybatisCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, WantBook.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
        TableInfoHelper.initTableInfo(assistant, Book.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void testMyMatchAlertsExcludesOwnAndOverBudgetBooks() {
        WantBook want = new WantBook();
        want.setId(1L);
        want.setBuyerId(2L);
        want.setTitle("编译原理");
        want.setCategory("教材");
        want.setMaxPrice(new BigDecimal("30.00"));
        want.setStatus(1);

        Book ownBook = new Book();
        ownBook.setId(10L);
        ownBook.setSellerId(2L);
        ownBook.setTitle("编译原理（本人发布）");
        ownBook.setCategory("教材");
        ownBook.setPrice(new BigDecimal("20.00"));

        Book overBudgetBook = new Book();
        overBudgetBook.setId(11L);
        overBudgetBook.setSellerId(1L);
        overBudgetBook.setTitle("编译原理精装版");
        overBudgetBook.setCategory("教材");
        overBudgetBook.setPrice(new BigDecimal("60.00"));

        Book matchedBook = new Book();
        matchedBook.setId(12L);
        matchedBook.setSellerId(1L);
        matchedBook.setTitle("编译原理（龙书第2版）");
        matchedBook.setCategory("教材");
        matchedBook.setConditionLevel(9);
        matchedBook.setPrice(new BigDecimal("25.00"));

        User seller = new User();
        seller.setId(1L);
        seller.setNickname("张学长");
        seller.setDept("计算机学院");

        when(wantBookMapper.selectList(any())).thenReturn(List.of(want));
        when(bookMapper.selectList(any())).thenReturn(List.of(ownBook, overBudgetBook, matchedBook));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(seller));

        Map<String, Object> res = wantBookService.myMatchAlerts(2L);
        assertEquals(1, res.get("totalMatchedWants"));
        assertEquals(1, res.get("totalMatchedBooks"));

        List<Map<String, Object>> items = (List<Map<String, Object>>) res.get("items");
        List<Book> books = (List<Book>) items.get(0).get("books");
        assertEquals(1, books.size());
        assertEquals(12L, books.get(0).getId());
        assertEquals("张学长", books.get(0).getSellerNickname());
    }

    @Test
    void testMyMatchAlertsReturnsEmptyWhenNoOpenWants() {
        when(wantBookMapper.selectList(any())).thenReturn(Collections.emptyList());

        Map<String, Object> res = wantBookService.myMatchAlerts(2L);
        assertEquals(0, res.get("totalMatchedWants"));
        assertEquals(0, res.get("totalMatchedBooks"));
        verify(bookMapper, never()).selectList(any());
    }
}

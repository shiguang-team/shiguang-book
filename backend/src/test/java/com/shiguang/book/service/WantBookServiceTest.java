package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.WantBookDTO;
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class WantBookServiceTest {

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
    void testCreateAndFillBuyer() {
        WantBookDTO dto = new WantBookDTO();
        dto.setTitle("  编译原理  ");
        dto.setCategory("教材");
        dto.setMaxPrice(new BigDecimal("30.00"));
        dto.setDept("");
        dto.setDescription("急求");

        User buyer = new User();
        buyer.setId(5L);
        buyer.setNickname("小李");
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(buyer));

        WantBook created = wantBookService.create(5L, dto);
        assertEquals("编译原理", created.getTitle());
        assertEquals("全校通用", created.getDept());
        assertEquals(1, created.getStatus());
        assertEquals("小李", created.getBuyerNickname());
        verify(wantBookMapper).insert(any(WantBook.class));
    }

    @Test
    void testPageReturnsPopulatedBuyerNicknames() {
        WantBook want = new WantBook();
        want.setId(1L);
        want.setBuyerId(3L);
        Page<WantBook> mockPage = new Page<>(1, 12);
        mockPage.setRecords(List.of(want));
        mockPage.setTotal(1);

        User buyer = new User();
        buyer.setId(3L);
        buyer.setNickname("陈同学");

        when(wantBookMapper.selectPage(any(), any())).thenReturn(mockPage);
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(buyer));

        Page<WantBook> page = wantBookService.page(1, 12, "算法", "教材", "计算机学院", 1);
        assertEquals(1, page.getTotal());
        assertEquals("陈同学", page.getRecords().get(0).getBuyerNickname());
    }

    @Test
    void testChangeStatusAndDeleteCheckOwnership() {
        WantBook existing = new WantBook();
        existing.setId(9L);
        existing.setBuyerId(2L);
        existing.setStatus(1);
        when(wantBookMapper.selectById(9L)).thenReturn(existing);

        assertEquals(403, assertThrows(BizException.class,
                () -> wantBookService.changeStatus(99L, 9L, 0)).getCode());
        assertEquals(400, assertThrows(BizException.class,
                () -> wantBookService.changeStatus(2L, 9L, 7)).getCode());

        WantBook updated = wantBookService.changeStatus(2L, 9L, 0);
        assertEquals(0, updated.getStatus());
        verify(wantBookMapper).updateById(existing);

        assertEquals(403, assertThrows(BizException.class, () -> wantBookService.delete(88L, 9L)).getCode());
        wantBookService.delete(2L, 9L);
        verify(wantBookMapper).deleteById(9L);
    }

    @Test
    void testMatchBooksThrows404WhenWantMissing() {
        when(wantBookMapper.selectById(404L)).thenReturn(null);
        BizException ex = assertThrows(BizException.class, () -> wantBookService.matchBooks(404L));
        assertEquals(404, ex.getCode());
        verify(bookMapper, never()).selectList(any());
    }

    @Test
    void testMatchBooksReturnsEmptyWhenNoCandidates() {
        WantBook want = new WantBook();
        want.setId(1L);
        want.setTitle("深入理解计算机系统");
        want.setMaxPrice(new BigDecimal("45.00"));
        when(wantBookMapper.selectById(1L)).thenReturn(want);
        when(bookMapper.selectList(any())).thenReturn(Collections.emptyList());

        List<Book> matches = wantBookService.matchBooks(1L);
        assertTrue(matches.isEmpty());
        verify(userMapper, never()).selectBatchIds(any());
    }

    @Test
    void testMatchBooksRanksExactAndSameCategoryHigherAndFillsSeller() {
        WantBook want = new WantBook();
        want.setId(1L);
        want.setTitle("深入理解计算机系统（CSAPP）");
        want.setCategory("教材");
        want.setMaxPrice(new BigDecimal("45.00"));

        Book exactSameCategory = new Book();
        exactSameCategory.setId(101L);
        exactSameCategory.setTitle("深入理解计算机系统（CSAPP 原书第3版）");
        exactSameCategory.setCategory("教材");
        exactSameCategory.setConditionLevel(8);
        exactSameCategory.setPrice(new BigDecimal("42.00"));
        exactSameCategory.setSellerId(10L);

        Book relatedDiffCategory = new Book();
        relatedDiffCategory.setId(102L);
        relatedDiffCategory.setTitle("深入理解计算机系统习题解答");
        relatedDiffCategory.setCategory("课外");
        relatedDiffCategory.setConditionLevel(10);
        relatedDiffCategory.setPrice(new BigDecimal("25.00"));
        relatedDiffCategory.setSellerId(10L);

        Book unrelated = new Book();
        unrelated.setId(103L);
        unrelated.setTitle("高等数学第七版");
        unrelated.setCategory("教材");
        unrelated.setConditionLevel(9);
        unrelated.setPrice(new BigDecimal("18.00"));
        unrelated.setSellerId(10L);

        User seller = new User();
        seller.setId(10L);
        seller.setNickname("学长小张");
        seller.setDept("计算机学院");

        when(wantBookMapper.selectById(1L)).thenReturn(want);
        when(bookMapper.selectList(any())).thenReturn(List.of(relatedDiffCategory, unrelated, exactSameCategory));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(seller));

        List<Book> matches = wantBookService.matchBooks(1L);
        assertEquals(2, matches.size());
        assertEquals(101L, matches.get(0).getId());
        assertEquals(102L, matches.get(1).getId());
        assertEquals("学长小张", matches.get(0).getSellerNickname());
        assertEquals("计算机学院", matches.get(0).getSellerDept());
    }
}
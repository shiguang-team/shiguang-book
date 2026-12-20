package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.BookQuery;
import com.shiguang.book.dto.WantBookDTO;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.Favorite;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.FavoriteMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookAndWantGammaTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private UserMapper userMapper;

    @Mock
    private FavoriteMapper favoriteMapper;

    @Mock
    private WantBookMapper wantBookMapper;

    @InjectMocks
    private BookService bookService;

    @InjectMocks
    private WantBookService wantBookService;

    @BeforeAll
    static void initMybatisCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Book.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
        TableInfoHelper.initTableInfo(assistant, Favorite.class);
        TableInfoHelper.initTableInfo(assistant, WantBook.class);
    }

    @BeforeEach
    void injectOptionalFavoriteMapper() {
        ReflectionTestUtils.setField(bookService, "favoriteMapper", favoriteMapper);
    }

    @Test
    void testBookPageRejectsInvertedPriceRangeWith400() {
        BookQuery q = new BookQuery();
        q.setMinPrice(new BigDecimal("50.00"));
        q.setMaxPrice(new BigDecimal("10.00"));

        BizException ex = assertThrows(BizException.class, () -> bookService.page(q));
        assertEquals(400, ex.getCode());
        verify(bookMapper, never()).selectPage(any(), any());
    }

    @Test
    void testBookDetailAndPageBatchFillFavoriteCount() {
        Book b = new Book();
        b.setId(10L);
        b.setSellerId(2L);

        User seller = new User();
        seller.setId(2L);
        seller.setNickname("张学长");

        Favorite f1 = new Favorite();
        f1.setBookId(10L);
        Favorite f2 = new Favorite();
        f2.setBookId(10L);

        when(bookMapper.selectById(10L)).thenReturn(b);
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(seller));
        when(favoriteMapper.selectList(any())).thenReturn(List.of(f1, f2));

        Book detail = bookService.detail(10L);
        assertEquals(2L, detail.getFavoriteCount());
    }

    @Test
    void testWantUpdateValidatesOwnershipAndNormalizesFields() {
        WantBook existing = new WantBook();
        existing.setId(7L);
        existing.setBuyerId(2L);
        when(wantBookMapper.selectById(7L)).thenReturn(existing);
        when(wantBookMapper.selectById(404L)).thenReturn(null);

        WantBookDTO dto = new WantBookDTO();
        dto.setTitle("  操作系统概念  ");
        dto.setCategory(" 考研 ");
        dto.setMaxPrice(new BigDecimal("35.00"));
        dto.setDept("  ");
        dto.setDescription("  带课后习题  ");

        assertEquals(403, assertThrows(BizException.class,
                () -> wantBookService.update(99L, 7L, dto)).getCode());
        assertEquals(404, assertThrows(BizException.class,
                () -> wantBookService.update(2L, 404L, dto)).getCode());

        WantBook updated = wantBookService.update(2L, 7L, dto);
        assertEquals("操作系统概念", updated.getTitle());
        assertEquals("考研", updated.getCategory());
        assertEquals("全校通用", updated.getDept());
        assertEquals("带课后习题", updated.getDescription());
        verify(wantBookMapper).updateById(existing);
    }

    @Test
    void testWantListDeptsReturnsDistinctSortedDepts() {
        WantBook w1 = new WantBook();
        w1.setDept("软件学院");
        WantBook w2 = new WantBook();
        w2.setDept("计算机学院");
        WantBook w3 = new WantBook();
        w3.setDept("软件学院");
        WantBook w4 = new WantBook();
        w4.setDept("   ");

        when(wantBookMapper.selectList(any())).thenReturn(List.of(w1, w2, w3, w4));
        assertEquals(List.of("计算机学院", "软件学院"), wantBookService.listDepts());
    }

    @Test
    void testMatchBooksMatchesEnglishAcronymInParentheses() {
        WantBook want = new WantBook();
        want.setId(1L);
        want.setTitle("深入理解计算机系统（CSAPP）");
        want.setCategory("教材");
        want.setMaxPrice(new BigDecimal("50.00"));

        Book acronymBook = new Book();
        acronymBook.setId(201L);
        acronymBook.setTitle("CSAPP 原书第3版影印");
        acronymBook.setCategory("教材");
        acronymBook.setConditionLevel(9);
        acronymBook.setPrice(new BigDecimal("40.00"));
        acronymBook.setSellerId(3L);

        when(wantBookMapper.selectById(1L)).thenReturn(want);
        when(bookMapper.selectList(any())).thenReturn(List.of(acronymBook));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of());

        List<Book> matches = wantBookService.matchBooks(1L);
        assertEquals(1, matches.size());
        assertEquals(201L, matches.get(0).getId());
    }
}

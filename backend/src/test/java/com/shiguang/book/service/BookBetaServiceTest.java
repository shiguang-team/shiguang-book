package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.BookDTO;
import com.shiguang.book.dto.BookQuery;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.User;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.UserMapper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookBetaServiceTest {

    @Mock
    private BookMapper bookMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private BookService bookService;

    @BeforeAll
    static void initMybatisCache() {
        MapperBuilderAssistant assistant = new MapperBuilderAssistant(new MybatisConfiguration(), "");
        TableInfoHelper.initTableInfo(assistant, Book.class);
        TableInfoHelper.initTableInfo(assistant, User.class);
    }

    @Test
    void testCreateNormalizesMultiImagesAndIsbn() {
        BookDTO dto = new BookDTO();
        dto.setTitle("CSAPP");
        dto.setCategory("教材");
        dto.setConditionLevel(9);
        dto.setPrice(new BigDecimal("45.00"));
        dto.setImages(" /files/a.jpg , /files/b.jpg , /files/c.jpg ");
        dto.setIsbn("978-7-111-54493-7");
        dto.setAuthor(" Randal ");

        Book saved = bookService.create(1L, dto);
        assertEquals("/files/a.jpg", saved.getCover());
        assertEquals("/files/a.jpg,/files/b.jpg,/files/c.jpg", saved.getImages());
        assertEquals("9787111544937", saved.getIsbn());
        assertEquals("Randal", saved.getAuthor());
    }

    @Test
    void testPageWithEmptyDeptUsersReturnsEmptyPageWithoutQueryingBooks() {
        when(userMapper.selectList(any())).thenReturn(Collections.emptyList());
        BookQuery q = new BookQuery();
        q.setDept("不存在的学院");

        Page<Book> page = bookService.page(q);
        assertTrue(page.getRecords().isEmpty());
        verify(bookMapper, never()).selectPage(any(), any());
    }

    @Test
    void testPageWithMatchingDeptQueriesBooks() {
        User u = new User();
        u.setId(3L);
        u.setNickname("陈同学");
        u.setDept("计算机学院");

        Book b = new Book();
        b.setId(1L);
        b.setSellerId(3L);
        Page<Book> mockPage = new Page<>(1, 12);
        mockPage.setRecords(List.of(b));
        mockPage.setTotal(1);

        when(userMapper.selectList(any())).thenReturn(List.of(u));
        when(bookMapper.selectPage(any(), any())).thenReturn(mockPage);
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(u));

        BookQuery q = new BookQuery();
        q.setDept("计算机学院");
        Page<Book> res = bookService.page(q);

        assertEquals(1, res.getTotal());
        assertEquals("计算机学院", res.getRecords().get(0).getSellerDept());
    }

    @Test
    void testUpdateClearsBlankOptionalFieldsToNull() {
        Book existing = new Book();
        existing.setId(10L);
        existing.setSellerId(1L);
        existing.setCover("/files/old.jpg");
        existing.setImages("/files/old.jpg");
        existing.setAuthor("原作者");
        existing.setIsbn("9787111544937");
        existing.setDescription("旧描述");
        when(bookMapper.selectById(10L)).thenReturn(existing);

        BookDTO dto = new BookDTO();
        dto.setTitle("高数");
        dto.setCategory("教材");
        dto.setConditionLevel(9);
        dto.setPrice(new BigDecimal("15.00"));
        dto.setCover("");
        dto.setImages("");
        dto.setAuthor("   ");
        dto.setIsbn("");
        dto.setDescription("  ");

        Book updated = bookService.update(1L, 10L, dto);
        assertNull(updated.getCover());
        assertNull(updated.getImages());
        assertNull(updated.getAuthor());
        assertNull(updated.getIsbn());
        assertNull(updated.getDescription());
        verify(bookMapper).updateById(existing);
    }

    @Test
    void testListDeptsReturnsDistinctSortedDepts() {
        Book b1 = new Book();
        b1.setSellerId(1L);
        Book b2 = new Book();
        b2.setSellerId(2L);
        Book b3 = new Book();
        b3.setSellerId(3L);

        User u1 = new User();
        u1.setId(1L);
        u1.setDept("软件学院");
        User u2 = new User();
        u2.setId(2L);
        u2.setDept("计算机学院");
        User u3 = new User();
        u3.setId(3L);
        u3.setDept("软件学院");

        when(bookMapper.selectList(any())).thenReturn(List.of(b1, b2, b3));
        when(userMapper.selectBatchIds(any())).thenReturn(List.of(u1, u2, u3));

        List<String> depts = bookService.listDepts();
        assertEquals(List.of("计算机学院", "软件学院"), depts);
    }

    @Test
    void testChangeStatusRepeatedOffShelfAndRestoreBoundary() {
        Book existing = new Book();
        existing.setId(22L);
        existing.setSellerId(1L);
        existing.setStatus(1);
        when(bookMapper.selectById(22L)).thenReturn(existing);
        when(bookMapper.selectById(404L)).thenReturn(null);

        // 空白下架原因应归一化为 null
        Book firstOff = bookService.changeStatus(1L, 22L, 0, "   ");
        assertEquals(0, firstOff.getStatus());
        assertNull(firstOff.getOffShelfReason());

        // 重复下架更新原因，再恢复上架时应清空下架原因
        Book secondOff = bookService.changeStatus(1L, 22L, 0, "  已校内面交  ");
        assertEquals("已校内面交", secondOff.getOffShelfReason());

        Book restored = bookService.changeStatus(1L, 22L, 1, "不应保留");
        assertEquals(1, restored.getStatus());
        assertNull(restored.getOffShelfReason());

        // 非法状态、越权、不存在书籍边界校验
        assertEquals(400, assertThrows(BizException.class,
                () -> bookService.changeStatus(1L, 22L, null, null)).getCode());
        assertEquals(403, assertThrows(BizException.class,
                () -> bookService.changeStatus(99L, 22L, 0, "越权")).getCode());
        assertEquals(404, assertThrows(BizException.class,
                () -> bookService.changeStatus(1L, 404L, 0, "缺失")).getCode());
    }

    @Test
    void testConcurrentChangeStatusExecutesSafely() throws Exception {
        when(bookMapper.selectById(30L)).thenAnswer(inv -> {
            Book b = new Book();
            b.setId(30L);
            b.setSellerId(1L);
            b.setStatus(1);
            return b;
        });

        int threads = 8;
        int loops = 25;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();

        for (int t = 0; t < threads; t++) {
            final int tid = t;
            futures.add(pool.submit(() -> {
                start.await();
                int lastStatus = -1;
                for (int i = 0; i < loops; i++) {
                    int target = (tid + i) % 2;
                    Book res = bookService.changeStatus(1L, 30L, target, target == 0 ? "并发下架测试" : null);
                    lastStatus = res.getStatus();
                    assertEquals(target, lastStatus);
                    if (target == 1) {
                        assertNull(res.getOffShelfReason());
                    } else {
                        assertEquals("并发下架测试", res.getOffShelfReason());
                    }
                }
                return lastStatus;
            }));
        }

        start.countDown();
        for (Future<Integer> f : futures) {
            assertTrue(f.get() == 0 || f.get() == 1);
        }
        pool.shutdown();
        verify(bookMapper, times(threads * loops)).updateById(any(Book.class));
    }
}
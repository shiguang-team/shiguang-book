package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.BookDTO;
import com.shiguang.book.dto.BookQuery;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.Favorite;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.FavoriteMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import com.shiguang.book.websocket.MessageWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookMapper bookMapper;
    private final UserMapper userMapper;

    @Autowired(required = false)
    private FavoriteMapper favoriteMapper;

    @Autowired(required = false)
    private WantBookMapper wantBookMapper;

    @Autowired(required = false)
    private MessageWebSocketHandler messageWebSocketHandler;

    /** 首页列表 / 多条件分页检索 */
    public Page<Book> page(BookQuery q) {
        int pageNo = q.getPage() == null || q.getPage() < 1 ? 1 : q.getPage();
        int pageSize = q.getSize() == null || q.getSize() < 1 || q.getSize() > 50 ? 12 : q.getSize();
        if (q.getMinPrice() != null && q.getMaxPrice() != null && q.getMinPrice().compareTo(q.getMaxPrice()) > 0) {
            throw new BizException(400, "最低价不能高于最高价");
        }

        LambdaQueryWrapper<Book> w = new LambdaQueryWrapper<>();
        if (q.getOnlyOnSale() == null || q.getOnlyOnSale() == 1) {
            w.eq(Book::getStatus, 1);
        }
        if (StringUtils.hasText(q.getDept())) {
            List<User> deptUsers = userMapper.selectList(
                    new LambdaQueryWrapper<User>().eq(User::getDept, q.getDept().trim()));
            if (deptUsers == null || deptUsers.isEmpty()) {
                return new Page<>(pageNo, pageSize);
            }
            Set<Long> uids = deptUsers.stream().map(User::getId).collect(Collectors.toSet());
            w.in(Book::getSellerId, uids);
        }
        if (StringUtils.hasText(q.getKeyword())) {
            String kw = q.getKeyword().trim();
            w.and(x -> x.like(Book::getTitle, kw)
                    .or().like(Book::getDescription, kw)
                    .or().like(Book::getAuthor, kw)
                    .or().like(Book::getIsbn, kw));
        }
        if (StringUtils.hasText(q.getCategory())) {
            w.eq(Book::getCategory, q.getCategory().trim());
        }
        if (q.getMinPrice() != null) {
            w.ge(Book::getPrice, q.getMinPrice());
        }
        if (q.getMaxPrice() != null) {
            w.le(Book::getPrice, q.getMaxPrice());
        }
        switch (q.getSort() == null ? "newest" : q.getSort()) {
            case "priceAsc" -> w.orderByAsc(Book::getPrice);
            case "priceDesc" -> w.orderByDesc(Book::getPrice);
            case "conditionDesc" -> w.orderByDesc(Book::getConditionLevel).orderByDesc(Book::getCreatedAt);
            default -> w.orderByDesc(Book::getCreatedAt);
        }

        Page<Book> page = bookMapper.selectPage(new Page<>(pageNo, pageSize), w);
        fillSeller(page.getRecords());
        fillFavoriteCount(page.getRecords());
        return page;
    }

    public Book detail(Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BizException(404, "书籍不存在或已删除");
        }
        fillSeller(Collections.singletonList(book));
        fillFavoriteCount(Collections.singletonList(book));
        return book;
    }

    public Book create(Long uid, BookDTO dto) {
        Book book = new Book();
        copy(dto, book);
        book.setSellerId(uid);
        book.setStatus(1);
        book.setDeleted(0);
        book.setCreatedAt(LocalDateTime.now());
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.insert(book);
        notifyMatchingBuyers(book);
        return book;
    }

    public Book update(Long uid, Long id, BookDTO dto) {
        Book book = mustOwn(uid, id);
        copy(dto, book);
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);
        return book;
    }

    /** 上架 / 下架：0 下架（可附带原因） 1 上架（清空下架原因） */
    public Book changeStatus(Long uid, Long id, Integer status, String reason) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(400, "非法的书籍状态");
        }
        Book book = mustOwn(uid, id);
        book.setStatus(status);
        if (status == 0) {
            book.setOffShelfReason(StringUtils.hasText(reason) ? reason.trim() : null);
        } else {
            book.setOffShelfReason(null);
        }
        book.setUpdatedAt(LocalDateTime.now());
        bookMapper.updateById(book);
        return book;
    }

    /** 软删除，历史留言保留 */
    public void delete(Long uid, Long id) {
        mustOwn(uid, id);
        bookMapper.deleteById(id);
    }

    public List<Book> mine(Long uid) {
        List<Book> list = bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .eq(Book::getSellerId, uid)
                .orderByDesc(Book::getCreatedAt));
        fillSeller(list);
        fillFavoriteCount(list);
        return list;
    }

    /** 动态获取当前在售书籍涉及的卖家院系列表（去重排序） */
    public List<String> listDepts() {
        List<Book> onSaleBooks = bookMapper.selectList(
                new LambdaQueryWrapper<Book>()
                        .select(Book::getSellerId)
                        .eq(Book::getStatus, 1));
        if (onSaleBooks == null || onSaleBooks.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> sellerIds = onSaleBooks.stream()
                .map(Book::getSellerId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (sellerIds.isEmpty()) {
            return Collections.emptyList();
        }
        return userMapper.selectBatchIds(sellerIds).stream()
                .map(User::getDept)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    private void notifyMatchingBuyers(Book book) {
        if (wantBookMapper == null || messageWebSocketHandler == null || book == null) {
            return;
        }
        try {
            List<WantBook> openWants = wantBookMapper.selectList(
                    new LambdaQueryWrapper<WantBook>().eq(WantBook::getStatus, 1));
            if (openWants == null || openWants.isEmpty()) {
                return;
            }
            for (WantBook want : openWants) {
                if (Objects.equals(want.getBuyerId(), book.getSellerId())) {
                    continue;
                }
                if (want.getMaxPrice() != null && book.getPrice() != null
                        && book.getPrice().compareTo(want.getMaxPrice()) > 0) {
                    continue;
                }
                if (WantBookService.scoreCandidate(want, book) > 0) {
                    messageWebSocketHandler.pushWantMatch(
                            want.getBuyerId(), want.getId(), want.getTitle(), book.getId(), book.getTitle());
                }
            }
        } catch (Exception ignored) {
            // 通知失败不影响书籍发布主流程
        }
    }

    private Book mustOwn(Long uid, Long id) {
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BizException(404, "书籍不存在或已删除");
        }
        if (!Objects.equals(book.getSellerId(), uid)) {
            throw new BizException(403, "只能操作自己发布的书籍");
        }
        return book;
    }

    private void copy(BookDTO dto, Book book) {
        book.setTitle(dto.getTitle().trim());
        book.setCategory(dto.getCategory());
        book.setConditionLevel(dto.getConditionLevel());
        book.setPrice(dto.getPrice());
        book.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);

        String normalizedImages = null;
        if (StringUtils.hasText(dto.getImages())) {
            List<String> imgList = Arrays.stream(dto.getImages().split(","))
                    .map(String::trim)
                    .filter(StringUtils::hasText)
                    .limit(5)
                    .collect(Collectors.toList());
            if (!imgList.isEmpty()) {
                normalizedImages = String.join(",", imgList);
            }
        }
        String cover = StringUtils.hasText(dto.getCover()) ? dto.getCover().trim() : null;
        if (cover == null && normalizedImages != null) {
            cover = normalizedImages.split(",")[0];
        } else if (cover != null && normalizedImages == null) {
            normalizedImages = cover;
        }
        book.setCover(cover);
        book.setImages(normalizedImages);
        book.setAuthor(StringUtils.hasText(dto.getAuthor()) ? dto.getAuthor().trim() : null);
        book.setIsbn(StringUtils.hasText(dto.getIsbn()) ? dto.getIsbn().replaceAll("[\\s-]+", "") : null);
    }

    /** 批量回填卖家昵称/院系，避免 N+1 查询 */
    private void fillSeller(List<Book> books) {
        if (books == null || books.isEmpty()) {
            return;
        }
        Set<Long> ids = books.stream().map(Book::getSellerId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, User> map = new HashMap<>();
        for (User u : userMapper.selectBatchIds(ids)) {
            map.put(u.getId(), u);
        }
        for (Book b : books) {
            User u = map.get(b.getSellerId());
            if (u != null) {
                b.setSellerNickname(u.getNickname());
                b.setSellerDept(u.getDept());
            }
        }
    }

    /** 批量统计书籍收藏热度，避免 N+1 查询（#46） */
    private void fillFavoriteCount(List<Book> books) {
        if (favoriteMapper == null || books == null || books.isEmpty()) {
            return;
        }
        Set<Long> ids = books.stream().map(Book::getId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return;
        }
        List<Favorite> favs = favoriteMapper.selectList(new LambdaQueryWrapper<Favorite>()
                .select(Favorite::getBookId)
                .in(Favorite::getBookId, ids));
        Map<Long, Long> counts = (favs == null || favs.isEmpty())
                ? Collections.emptyMap()
                : favs.stream()
                .filter(f -> f.getBookId() != null)
                .collect(Collectors.groupingBy(Favorite::getBookId, Collectors.counting()));
        for (Book b : books) {
            b.setFavoriteCount(counts.getOrDefault(b.getId(), 0L));
        }
    }
}

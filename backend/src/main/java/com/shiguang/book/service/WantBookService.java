package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.WantBookDTO;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WantBookService {

    private static final Pattern ALIAS_PATTERN = Pattern.compile("[A-Za-z]{3,}");

    private final WantBookMapper wantBookMapper;
    private final UserMapper userMapper;
    private final BookMapper bookMapper;

    public Page<WantBook> page(Integer page, Integer size, String keyword, String category, String dept, Integer onlyOpen) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 || size > 50 ? 12 : size;

        LambdaQueryWrapper<WantBook> w = new LambdaQueryWrapper<>();
        if (onlyOpen == null || onlyOpen == 1) {
            w.eq(WantBook::getStatus, 1);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            w.and(x -> x.like(WantBook::getTitle, kw).or().like(WantBook::getDescription, kw));
        }
        if (StringUtils.hasText(category)) {
            w.eq(WantBook::getCategory, category.trim());
        }
        if (StringUtils.hasText(dept)) {
            w.eq(WantBook::getDept, dept.trim());
        }
        w.orderByDesc(WantBook::getCreatedAt);

        Page<WantBook> result = wantBookMapper.selectPage(new Page<>(pageNo, pageSize), w);
        fillBuyer(result.getRecords());
        return result;
    }

    public List<WantBook> mine(Long uid) {
        List<WantBook> list = wantBookMapper.selectList(new LambdaQueryWrapper<WantBook>()
                .eq(WantBook::getBuyerId, uid)
                .orderByDesc(WantBook::getCreatedAt));
        fillBuyer(list);
        return list;
    }

    /** 动态获取当前求购中记录涉及的院系列表（去重排序，#46） */
    public List<String> listDepts() {
        List<WantBook> list = wantBookMapper.selectList(new LambdaQueryWrapper<WantBook>()
                .select(WantBook::getDept)
                .eq(WantBook::getStatus, 1));
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream()
                .map(WantBook::getDept)
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .sorted()
                .collect(Collectors.toList());
    }

    public WantBook create(Long uid, WantBookDTO dto) {
        WantBook want = new WantBook();
        want.setTitle(dto.getTitle().trim());
        want.setCategory(dto.getCategory().trim());
        want.setMaxPrice(dto.getMaxPrice());
        want.setDept(StringUtils.hasText(dto.getDept()) ? dto.getDept().trim() : "全校通用");
        want.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
        want.setBuyerId(uid);
        want.setStatus(1);
        want.setDeleted(0);
        want.setCreatedAt(LocalDateTime.now());
        want.setUpdatedAt(LocalDateTime.now());
        wantBookMapper.insert(want);
        fillBuyer(Collections.singletonList(want));
        return want;
    }

    /** 编辑自己发布的求购信息（#46） */
    public WantBook update(Long uid, Long id, WantBookDTO dto) {
        WantBook want = mustOwn(uid, id);
        want.setTitle(dto.getTitle().trim());
        want.setCategory(dto.getCategory().trim());
        want.setMaxPrice(dto.getMaxPrice());
        want.setDept(StringUtils.hasText(dto.getDept()) ? dto.getDept().trim() : "全校通用");
        want.setDescription(StringUtils.hasText(dto.getDescription()) ? dto.getDescription().trim() : null);
        want.setUpdatedAt(LocalDateTime.now());
        wantBookMapper.updateById(want);
        fillBuyer(Collections.singletonList(want));
        return want;
    }

    public WantBook changeStatus(Long uid, Long id, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BizException(400, "非法的求购状态");
        }
        WantBook want = mustOwn(uid, id);
        want.setStatus(status);
        want.setUpdatedAt(LocalDateTime.now());
        wantBookMapper.updateById(want);
        fillBuyer(Collections.singletonList(want));
        return want;
    }

    public void delete(Long uid, Long id) {
        mustOwn(uid, id);
        wantBookMapper.deleteById(id);
    }

    /** 根据求购需求智能匹配当前在售书籍（#41 / #46） */
    public List<Book> matchBooks(Long wantId) {
        WantBook want = wantBookMapper.selectById(wantId);
        if (want == null) {
            throw new BizException(404, "求购信息不存在或已删除");
        }
        LambdaQueryWrapper<Book> w = new LambdaQueryWrapper<Book>().eq(Book::getStatus, 1);
        if (want.getMaxPrice() != null) {
            w.le(Book::getPrice, want.getMaxPrice());
        }
        List<Book> candidates = bookMapper.selectList(w);
        if (candidates == null || candidates.isEmpty()) {
            return Collections.emptyList();
        }
        List<Book> matched = rankMatches(want, candidates, 5);
        fillBookSeller(matched);
        return matched;
    }

    /** 获取当前登录用户处于「求购中」的智能匹配汇总提醒（#51） */
    public Map<String, Object> myMatchAlerts(Long uid) {
        List<WantBook> myOpenWants = wantBookMapper.selectList(new LambdaQueryWrapper<WantBook>()
                .eq(WantBook::getBuyerId, uid)
                .eq(WantBook::getStatus, 1)
                .orderByDesc(WantBook::getCreatedAt));
        if (myOpenWants == null || myOpenWants.isEmpty()) {
            return emptyAlertsResult();
        }
        List<Book> onSale = bookMapper.selectList(new LambdaQueryWrapper<Book>().eq(Book::getStatus, 1));
        if (onSale == null || onSale.isEmpty()) {
            return emptyAlertsResult();
        }

        List<Map<String, Object>> items = new ArrayList<>();
        List<Book> allMatchedBooks = new ArrayList<>();
        for (WantBook want : myOpenWants) {
            List<Book> candidates = onSale.stream()
                    .filter(b -> !Objects.equals(b.getSellerId(), uid))
                    .filter(b -> want.getMaxPrice() == null
                            || (b.getPrice() != null && b.getPrice().compareTo(want.getMaxPrice()) <= 0))
                    .collect(Collectors.toList());
            List<Book> matched = rankMatches(want, candidates, 3);
            if (!matched.isEmpty()) {
                allMatchedBooks.addAll(matched);
                Map<String, Object> entry = new LinkedHashMap<>();
                entry.put("wantId", want.getId());
                entry.put("wantTitle", want.getTitle());
                entry.put("maxPrice", want.getMaxPrice());
                entry.put("matchedCount", matched.size());
                entry.put("books", matched);
                items.add(entry);
            }
        }
        fillBookSeller(allMatchedBooks);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("totalMatchedWants", items.size());
        res.put("totalMatchedBooks", allMatchedBooks.size());
        res.put("items", items);
        return res;
    }

    public static int scoreCandidate(WantBook want, Book book) {
        if (want == null || book == null) {
            return 0;
        }
        String coreTitle = normalizeTitle(want.getTitle());
        List<String> aliases = extractAliases(want.getTitle());
        return scoreMatch(want, coreTitle, aliases, book);
    }

    private List<Book> rankMatches(WantBook want, List<Book> candidates, int limit) {
        String coreTitle = normalizeTitle(want.getTitle());
        List<String> aliases = extractAliases(want.getTitle());
        return candidates.stream()
                .map(b -> Map.entry(b, scoreMatch(want, coreTitle, aliases, b)))
                .filter(e -> e.getValue() > 0)
                .sorted(Comparator.<Map.Entry<Book, Integer>>comparingInt(Map.Entry::getValue).reversed()
                        .thenComparing(e -> e.getKey().getConditionLevel() == null ? 0 : e.getKey().getConditionLevel(),
                                Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    private Map<String, Object> emptyAlertsResult() {
        Map<String, Object> res = new LinkedHashMap<>();
        res.put("totalMatchedWants", 0);
        res.put("totalMatchedBooks", 0);
        res.put("items", Collections.emptyList());
        return res;
    }

    private static int scoreMatch(WantBook want, String coreTitle, List<String> aliases, Book book) {
        int score = 0;
        String rawLower = book.getTitle() == null ? "" : book.getTitle().toLowerCase(Locale.ROOT);
        String bTitle = normalizeTitle(book.getTitle());
        if (StringUtils.hasText(coreTitle) && StringUtils.hasText(bTitle)) {
            if (bTitle.contains(coreTitle) || coreTitle.contains(bTitle)) {
                score += 60;
            } else {
                int overlap = 0;
                for (char c : coreTitle.toCharArray()) {
                    if (bTitle.indexOf(c) >= 0) overlap++;
                }
                if (overlap >= Math.max(2, coreTitle.length() / 2)) {
                    score += overlap * 5;
                }
            }
        }
        for (String alias : aliases) {
            if (rawLower.contains(alias)) {
                score += 15;
                break;
            }
        }
        if (score == 0) {
            return 0;
        }
        if (Objects.equals(want.getCategory(), book.getCategory())) {
            score += 20;
        }
        return score;
    }

    private static List<String> extractAliases(String title) {
        if (!StringUtils.hasText(title)) {
            return Collections.emptyList();
        }
        List<String> aliases = new ArrayList<>();
        Matcher matcher = ALIAS_PATTERN.matcher(title);
        while (matcher.find()) {
            aliases.add(matcher.group().toLowerCase(Locale.ROOT));
        }
        return aliases;
    }

    private static String normalizeTitle(String title) {
        if (!StringUtils.hasText(title)) return "";
        return title.replaceAll("[（(].*?[）)]", "")
                .replaceAll("[\\s·：:第版0-9]+", "")
                .toLowerCase(Locale.ROOT);
    }

    private WantBook mustOwn(Long uid, Long id) {
        WantBook want = wantBookMapper.selectById(id);
        if (want == null) {
            throw new BizException(404, "求购信息不存在或已删除");
        }
        if (!Objects.equals(want.getBuyerId(), uid)) {
            throw new BizException(403, "只能操作自己发布的求购信息");
        }
        return want;
    }

    private void fillBuyer(List<WantBook> list) {
        if (list == null || list.isEmpty()) return;
        Set<Long> ids = list.stream().map(WantBook::getBuyerId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) return;
        Map<Long, User> map = new HashMap<>();
        for (User u : userMapper.selectBatchIds(ids)) {
            map.put(u.getId(), u);
        }
        for (WantBook w : list) {
            User u = map.get(w.getBuyerId());
            if (u != null) w.setBuyerNickname(u.getNickname());
        }
    }

    private void fillBookSeller(List<Book> books) {
        if (books == null || books.isEmpty()) return;
        Set<Long> ids = books.stream().map(Book::getSellerId).filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) return;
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
}

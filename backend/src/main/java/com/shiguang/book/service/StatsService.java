package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shiguang.book.entity.Book;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.BookMapper;
import com.shiguang.book.mapper.MessageMapper;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 校园二手书与求购活跃度统计概览服务（#51）。
 */
@Service
@RequiredArgsConstructor
public class StatsService {

    private final BookMapper bookMapper;
    private final WantBookMapper wantBookMapper;
    private final UserMapper userMapper;
    private final MessageMapper messageMapper;

    public Map<String, Object> overview() {
        long onSaleBookCount = safeCount(bookMapper.selectCount(
                new LambdaQueryWrapper<Book>().eq(Book::getStatus, 1)));
        long totalBookCount = safeCount(bookMapper.selectCount(null));
        long openWantCount = safeCount(wantBookMapper.selectCount(
                new LambdaQueryWrapper<WantBook>().eq(WantBook::getStatus, 1)));
        long fulfilledWantCount = safeCount(wantBookMapper.selectCount(
                new LambdaQueryWrapper<WantBook>().eq(WantBook::getStatus, 0)));
        long totalMessageCount = safeCount(messageMapper.selectCount(null));

        List<Map<String, Object>> deptStats = computeDeptStats();

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("onSaleBookCount", onSaleBookCount);
        res.put("totalBookCount", totalBookCount);
        res.put("openWantCount", openWantCount);
        res.put("fulfilledWantCount", fulfilledWantCount);
        res.put("totalMessageCount", totalMessageCount);
        res.put("deptStats", deptStats);
        return res;
    }

    private List<Map<String, Object>> computeDeptStats() {
        Map<String, Long> onSaleByDept = new HashMap<>();
        List<Book> onSaleBooks = bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .select(Book::getSellerId)
                .eq(Book::getStatus, 1));
        if (onSaleBooks != null && !onSaleBooks.isEmpty()) {
            Set<Long> sellerIds = onSaleBooks.stream()
                    .map(Book::getSellerId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<Long, String> sellerDeptMap = new HashMap<>();
            if (!sellerIds.isEmpty()) {
                List<User> sellers = userMapper.selectBatchIds(sellerIds);
                if (sellers != null) {
                    for (User u : sellers) {
                        if (isCountableDept(u.getDept())) {
                            sellerDeptMap.put(u.getId(), u.getDept().trim());
                        }
                    }
                }
            }
            for (Book b : onSaleBooks) {
                String dept = sellerDeptMap.get(b.getSellerId());
                if (dept != null) {
                    onSaleByDept.merge(dept, 1L, Long::sum);
                }
            }
        }

        Map<String, Long> wantByDept = new HashMap<>();
        List<WantBook> openWants = wantBookMapper.selectList(new LambdaQueryWrapper<WantBook>()
                .select(WantBook::getDept)
                .eq(WantBook::getStatus, 1));
        if (openWants != null) {
            for (WantBook w : openWants) {
                if (isCountableDept(w.getDept()) && !"全校通用".equals(w.getDept().trim())) {
                    wantByDept.merge(w.getDept().trim(), 1L, Long::sum);
                }
            }
        }

        Set<String> allDepts = new HashSet<>();
        allDepts.addAll(onSaleByDept.keySet());
        allDepts.addAll(wantByDept.keySet());
        if (allDepts.isEmpty()) {
            return Collections.emptyList();
        }

        return allDepts.stream()
                .map(dept -> {
                    long onSale = onSaleByDept.getOrDefault(dept, 0L);
                    long want = wantByDept.getOrDefault(dept, 0L);
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("dept", dept);
                    item.put("onSaleCount", onSale);
                    item.put("wantCount", want);
                    item.put("activityScore", onSale + want);
                    return item;
                })
                .sorted(Comparator.<Map<String, Object>>comparingLong(m -> (Long) m.get("activityScore")).reversed()
                        .thenComparing(Comparator.<Map<String, Object>>comparingLong(m -> (Long) m.get("onSaleCount")).reversed())
                        .thenComparing(m -> (String) m.get("dept")))
                .limit(6)
                .collect(Collectors.toList());
    }

    private boolean isCountableDept(String dept) {
        return StringUtils.hasText(dept) && !"未填写".equals(dept.trim());
    }

    private long safeCount(Long val) {
        return val == null ? 0L : val;
    }
}

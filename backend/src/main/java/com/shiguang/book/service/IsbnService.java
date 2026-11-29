package com.shiguang.book.service;

import com.shiguang.book.common.BizException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * ISBN 校验与本地高校常见教材元数据识别回填服务（Beta #35）。
 */
@Service
public class IsbnService {

    private record BookMeta(String title, String author, String category) {
    }

    private static final Map<String, BookMeta> LOCAL_CATALOG = Map.ofEntries(
            Map.entry("9787111544937", new BookMeta("深入理解计算机系统（原书第3版）", "Randal E. Bryant", "教材")),
            Map.entry("9787111407010", new BookMeta("算法导论（原书第3版）", "Thomas H. Cormen", "教材")),
            Map.entry("9787115451637", new BookMeta("现代软件工程：构建之法（第3版）", "邹欣", "教材")),
            Map.entry("9787111599715", new BookMeta("计算机网络：自顶向下方法（原书第7版）", "James F. Kurose", "教材")),
            Map.entry("9787040396638", new BookMeta("高等数学（第七版 上册）", "同济大学数学系", "教材")),
            Map.entry("9787040396614", new BookMeta("工程数学 线性代数（第六版）", "同济大学数学系", "教材")),
            Map.entry("9787040238969", new BookMeta("概率论与数理统计（第四版）", "盛骤 等", "教材")),
            Map.entry("9787111213826", new BookMeta("Java 编程思想（第4版）", "Bruce Eckel", "课外")),
            Map.entry("9787302147510", new BookMeta("数据结构（C语言版）", "严蔚敏 / 吴伟民", "考研")),
            Map.entry("9787121470004", new BookMeta("王道计算机组成原理考研复习指导", "王道论坛", "考研"))
    );

    public Map<String, Object> lookup(String rawIsbn) {
        if (!StringUtils.hasText(rawIsbn)) {
            throw new BizException(400, "请输入 ISBN 编号");
        }
        String clean = rawIsbn.replaceAll("[\\s-]+", "").toUpperCase();
        if (!isValidIsbn(clean)) {
            throw new BizException(400, "ISBN 格式或校验位不正确（需为合法 10 位或 13 位 ISBN）");
        }

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("isbn", clean);
        res.put("valid", true);
        BookMeta meta = LOCAL_CATALOG.get(clean);
        if (meta != null) {
            res.put("found", true);
            res.put("title", meta.title());
            res.put("author", meta.author());
            res.put("category", meta.category());
        } else {
            res.put("found", false);
        }
        return res;
    }

    public boolean isValidIsbn(String clean) {
        if (clean == null) {
            return false;
        }
        if (clean.matches("\\d{13}")) {
            int sum = 0;
            for (int i = 0; i < 12; i++) {
                int d = clean.charAt(i) - '0';
                sum += (i % 2 == 0) ? d : d * 3;
            }
            int check = (10 - (sum % 10)) % 10;
            return check == (clean.charAt(12) - '0');
        }
        if (clean.matches("\\d{9}[\\dX]")) {
            int sum = 0;
            for (int i = 0; i < 9; i++) {
                sum += (10 - i) * (clean.charAt(i) - '0');
            }
            char last = clean.charAt(9);
            sum += (last == 'X') ? 10 : (last - '0');
            return sum % 11 == 0;
        }
        return false;
    }
}
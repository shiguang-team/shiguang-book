package com.shiguang.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.book.common.BizException;
import com.shiguang.book.dto.WantBookDTO;
import com.shiguang.book.entity.User;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.mapper.UserMapper;
import com.shiguang.book.mapper.WantBookMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class WantBookService {

    private final WantBookMapper wantBookMapper;
    private final UserMapper userMapper;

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
        if (list == null || list.isEmpty()) {
            return;
        }
        Set<Long> ids = list.stream().map(WantBook::getBuyerId)
                .filter(Objects::nonNull).collect(Collectors.toSet());
        if (ids.isEmpty()) {
            return;
        }
        Map<Long, User> map = new HashMap<>();
        for (User u : userMapper.selectBatchIds(ids)) {
            map.put(u.getId(), u);
        }
        for (WantBook w : list) {
            User u = map.get(w.getBuyerId());
            if (u != null) {
                w.setBuyerNickname(u.getNickname());
            }
        }
    }
}
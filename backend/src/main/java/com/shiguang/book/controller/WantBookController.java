package com.shiguang.book.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shiguang.book.common.CurrentUser;
import com.shiguang.book.common.Result;
import com.shiguang.book.dto.WantBookDTO;
import com.shiguang.book.entity.WantBook;
import com.shiguang.book.service.WantBookService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/wants")
@RequiredArgsConstructor
public class WantBookController {

    private final WantBookService wantBookService;

    @GetMapping
    public Result<Page<WantBook>> page(@RequestParam(required = false) Integer page,
                                       @RequestParam(required = false) Integer size,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) String category,
                                       @RequestParam(required = false) String dept,
                                       @RequestParam(required = false) Integer onlyOpen) {
        return Result.ok(wantBookService.page(page, size, keyword, category, dept, onlyOpen));
    }

    @GetMapping("/mine")
    public Result<List<WantBook>> mine(HttpServletRequest request) {
        return Result.ok(wantBookService.mine(CurrentUser.get(request)));
    }

    /** 当前登录用户的求购智能匹配提醒列表（#51） */
    @GetMapping("/my-matches")
    public Result<Map<String, Object>> myMatches(HttpServletRequest request) {
        return Result.ok(wantBookService.myMatchAlerts(CurrentUser.get(request)));
    }

    /** 动态获取求购专区涉及的院系列表（#46） */
    @GetMapping("/depts")
    public Result<List<String>> depts() {
        return Result.ok(wantBookService.listDepts());
    }

    @GetMapping("/{id}/matches")
    public Result<List<com.shiguang.book.entity.Book>> matches(@PathVariable Long id) {
        return Result.ok(wantBookService.matchBooks(id));
    }

    @PostMapping
    public Result<WantBook> create(HttpServletRequest request, @Valid @RequestBody WantBookDTO dto) {
        return Result.ok(wantBookService.create(CurrentUser.get(request), dto));
    }

    /** 编辑自己的求购记录（#46） */
    @PutMapping("/{id}")
    public Result<WantBook> update(HttpServletRequest request,
                                   @PathVariable Long id,
                                   @Valid @RequestBody WantBookDTO dto) {
        return Result.ok(wantBookService.update(CurrentUser.get(request), id, dto));
    }

    @PutMapping("/{id}/status")
    public Result<WantBook> changeStatus(HttpServletRequest request,
                                         @PathVariable Long id,
                                         @RequestParam Integer status) {
        return Result.ok(wantBookService.changeStatus(CurrentUser.get(request), id, status));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(HttpServletRequest request, @PathVariable Long id) {
        wantBookService.delete(CurrentUser.get(request), id);
        return Result.ok();
    }
}

package com.shiguang.book.controller;

import com.shiguang.book.common.Result;
import com.shiguang.book.service.IsbnService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/isbn")
@RequiredArgsConstructor
public class IsbnController {

    private final IsbnService isbnService;

    /** 根据 ISBN 校验并回填常见教材信息 */
    @GetMapping("/{isbn}")
    public Result<Map<String, Object>> lookup(@PathVariable String isbn) {
        return Result.ok(isbnService.lookup(isbn));
    }
}
package com.book.controller;

import com.book.common.R;
import com.book.service.CategoryService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/api")
public class CategoryController {

    @Resource
    private CategoryService categoryService;

    @GetMapping("/categories")
    public R<?> list() {
        return R.ok(categoryService.listAll());
    }

    @PostMapping("/categories")
    public R<Void> add(@RequestParam String name,
                        @RequestParam(required = false) Long parentId) {
        return categoryService.add(name, parentId) ? R.ok() : R.fail("添加失败");
    }
}

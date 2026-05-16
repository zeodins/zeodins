package com.book.controller;

import com.book.common.R;
import com.book.service.BorrowService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/api")
public class BorrowController {

    @Resource
    private BorrowService borrowService;

    @PostMapping("/borrow/{bookId}")
    public R<Void> borrow(@PathVariable Long bookId, @RequestParam String userName) {
        return borrowService.borrow(bookId, userName) ? R.ok() : R.fail("借阅失败，库存不足或图书不存在");
    }

    @PostMapping("/return/{recordId}")
    public R<Void> returnBook(@PathVariable Long recordId) {
        return borrowService.returnBook(recordId) ? R.ok() : R.fail("归还失败");
    }

    @GetMapping("/borrow/records")
    public R<?> records(@RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(borrowService.pageRecords(page, size));
    }
}

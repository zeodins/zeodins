package com.book.controller;

import com.book.common.R;
import com.book.dto.BookDTO;
import com.book.dto.BookSearchDTO;
import com.book.dto.PageDTO;
import com.book.service.BookService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/api")
public class BookController {

    @Resource
    private BookService bookService;

    @GetMapping("/books")
    public R<PageDTO<BookDTO>> list(@RequestParam(defaultValue = "1") Integer page,
                                     @RequestParam(defaultValue = "10") Integer size) {
        return R.ok(bookService.pageList(page, size));
    }

    @GetMapping("/books/{id}")
    public R<BookDTO> get(@PathVariable Long id) {
        BookDTO dto = bookService.getBookById(id);
        return dto != null ? R.ok(dto) : R.fail("图书不存在");
    }

    @PostMapping("/books")
    public R<Void> add(@RequestBody BookDTO book) {
        return bookService.add(book) ? R.ok() : R.fail("添加失败");
    }

    @PutMapping("/books/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody BookDTO book) {
        book.setId(id);
        return bookService.update(book) ? R.ok() : R.fail("修改失败");
    }

    @DeleteMapping("/books/{id}")
    public R<Void> delete(@PathVariable Long id) {
        return bookService.delete(id) ? R.ok() : R.fail("删除失败");
    }

    @PostMapping("/books/search")
    public R<PageDTO<BookDTO>> search(@RequestBody BookSearchDTO search) {
        return R.ok(bookService.search(search.getKeyword(), search.getCategoryId(),
                search.getPage(), search.getSize()));
    }

    @GetMapping("/books/top")
    public R<?> top() {
        return R.ok(bookService.topBooks());
    }
}

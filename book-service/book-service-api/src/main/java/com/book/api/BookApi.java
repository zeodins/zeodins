package com.book.api;

import com.book.common.R;
import com.book.dto.*;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "book-service", path = "/api")
public interface BookApi {

    @GetMapping("/books")
    R<PageDTO<BookDTO>> listBooks(@RequestParam(defaultValue = "1") Integer page,
                                  @RequestParam(defaultValue = "10") Integer size);

    @GetMapping("/books/{id}")
    R<BookDTO> getBook(@PathVariable Long id);

    @PostMapping("/books")
    R<Void> addBook(@RequestBody BookDTO book);

    @PutMapping("/books/{id}")
    R<Void> updateBook(@PathVariable Long id, @RequestBody BookDTO book);

    @DeleteMapping("/books/{id}")
    R<Void> deleteBook(@PathVariable Long id);

    @GetMapping("/books/search")
    R<PageDTO<BookDTO>> searchBooks(@RequestBody BookSearchDTO search);

    @GetMapping("/categories")
    R<?> listCategories();

    @PostMapping("/categories")
    R<Void> addCategory(@RequestParam String name, @RequestParam(required = false) Long parentId);

    @PostMapping("/borrow/{bookId}")
    R<Void> borrowBook(@PathVariable Long bookId, @RequestParam String userName);

    @PostMapping("/return/{recordId}")
    R<Void> returnBook(@PathVariable Long recordId);

    @GetMapping("/borrow/records")
    R<PageDTO<BorrowDTO>> borrowRecords(@RequestParam(defaultValue = "1") Integer page,
                                        @RequestParam(defaultValue = "10") Integer size);

    @GetMapping("/books/top")
    R<?> topBooks();
}

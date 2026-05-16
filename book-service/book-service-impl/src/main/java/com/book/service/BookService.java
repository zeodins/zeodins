package com.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.dto.BookDTO;
import com.book.dto.PageDTO;
import com.book.entity.Book;
import com.book.mapper.BookMapper;
import com.book.utils.RedisKey;
import org.springframework.beans.BeanUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class BookService extends ServiceImpl<BookMapper, Book> {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private CoverImageService coverImageService;

    private BookDTO toDTO(Book book) {
        BookDTO dto = new BookDTO();
        BeanUtils.copyProperties(book, dto);
        if (book.getCoverImageId() != null) {
            dto.setCoverUrl("/api/cover/" + book.getCoverImageId());
        }
        return dto;
    }

    public PageDTO<BookDTO> pageList(int page, int size) {
        String cacheKey = RedisKey.bookListKey(page, size);
        PageDTO<BookDTO> cached = (PageDTO<BookDTO>) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;

        IPage<Book> p = page(new Page<>(page, size),
                new LambdaQueryWrapper<Book>().orderByDesc(Book::getCreateTime));
        List<BookDTO> records = p.getRecords().stream().map(this::toDTO).collect(Collectors.toList());
        PageDTO<BookDTO> result = new PageDTO<>();
        result.setRecords(records);
        result.setTotal(p.getTotal());
        result.setPage(page);
        result.setSize(size);

        redisTemplate.opsForValue().set(cacheKey, result, 5, TimeUnit.MINUTES);
        return result;
    }

    public BookDTO getBookById(Long id) {
        String cacheKey = RedisKey.bookKey(id);
        BookDTO cached = (BookDTO) redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) return cached;

        Book book = super.getById(id);
        if (book == null) return null;
        BookDTO dto = toDTO(book);
        redisTemplate.opsForValue().set(cacheKey, dto, 30, TimeUnit.MINUTES);
        return dto;
    }

    public boolean add(BookDTO dto) {
        Book book = new Book();
        BeanUtils.copyProperties(dto, book);
        book.setStatus(1);
        book.setCoverImageId(dto.getCoverImageId());
        clearListCache();
        return save(book);
    }

    public boolean update(BookDTO dto) {
        Book book = new Book();
        BeanUtils.copyProperties(dto, book);
        book.setCoverImageId(dto.getCoverImageId());
        redisTemplate.delete(RedisKey.bookKey(dto.getId()));
        clearListCache();
        return updateById(book);
    }

    public boolean delete(Long id) {
        redisTemplate.delete(RedisKey.bookKey(id));
        clearListCache();
        return removeById(id);
    }

    public PageDTO<BookDTO> search(String keyword, Long categoryId, int page, int size) {
        LambdaQueryWrapper<Book> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Book::getTitle, keyword).or().like(Book::getAuthor, keyword));
        }
        if (categoryId != null) {
            wrapper.eq(Book::getCategoryId, categoryId);
        }
        wrapper.orderByDesc(Book::getCreateTime);
        IPage<Book> p = page(new Page<>(page, size), wrapper);
        List<BookDTO> records = p.getRecords().stream().map(this::toDTO).collect(Collectors.toList());
        PageDTO<BookDTO> result = new PageDTO<>();
        result.setRecords(records);
        result.setTotal(p.getTotal());
        result.setPage(page);
        result.setSize(size);
        return result;
    }

    public List<BookDTO> topBooks() {
        List<BookDTO> cached = (List<BookDTO>) redisTemplate.opsForValue().get(RedisKey.BOOK_TOP);
        if (cached != null) return cached;

        List<BookDTO> list = baseMapper.selectTopBooks().stream().map(this::toDTO).collect(Collectors.toList());
        redisTemplate.opsForValue().set(RedisKey.BOOK_TOP, list, 10, TimeUnit.MINUTES);
        return list;
    }

    private void clearListCache() {
        redisTemplate.delete(RedisKey.BOOK_TOP);
    }
}

package com.book.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.dto.BorrowDTO;
import com.book.dto.PageDTO;
import com.book.entity.Book;
import com.book.entity.BorrowRecord;
import com.book.mapper.BookMapper;
import com.book.mapper.BorrowRecordMapper;
import com.book.utils.RedisKey;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class BorrowService extends ServiceImpl<BorrowRecordMapper, BorrowRecord> {

    @Resource
    private BookService bookService;

    @Resource
    private BookMapper bookMapper;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Transactional
    public boolean borrow(Long bookId, String userName) {
        Book book = bookMapper.selectById(bookId);
        if (book == null || book.getStock() == null || book.getStock() <= 0) {
            return false;
        }
        book.setStock(book.getStock() - 1);
        bookMapper.updateById(book);

        BorrowRecord record = new BorrowRecord();
        record.setBookId(bookId);
        record.setUserName(userName);
        record.setBorrowTime(LocalDateTime.now());
        record.setStatus(0);

        redisTemplate.delete(RedisKey.bookKey(bookId));
        redisTemplate.delete(RedisKey.BOOK_TOP);
        return save(record);
    }

    @Transactional
    public boolean returnBook(Long recordId) {
        BorrowRecord record = getById(recordId);
        if (record == null || record.getStatus() != 0) {
            return false;
        }
        record.setStatus(1);
        record.setReturnTime(LocalDateTime.now());
        updateById(record);

        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            book.setStock((book.getStock() == null ? 0 : book.getStock()) + 1);
            bookMapper.updateById(book);
            redisTemplate.delete(RedisKey.bookKey(record.getBookId()));
        }
        redisTemplate.delete(RedisKey.BOOK_TOP);
        return true;
    }

    public PageDTO<BorrowDTO> pageRecords(int page, int size) {
        IPage<BorrowRecord> p = page(new Page<>(page, size));
        List<Map<String, Object>> maps = baseMapper.selectRecordsWithBook();
        List<BorrowDTO> records = maps.stream().map(m -> {
            BorrowDTO dto = new BorrowDTO();
            dto.setId((Long) m.get("id"));
            dto.setBookId((Long) m.get("book_id"));
            dto.setBookTitle((String) m.get("book_title"));
            dto.setUserName((String) m.get("user_name"));
            dto.setBorrowTime((java.time.LocalDateTime) m.get("borrow_time"));
            dto.setReturnTime((java.time.LocalDateTime) m.get("return_time"));
            dto.setStatus((Integer) m.get("status"));
            return dto;
        }).collect(Collectors.toList());

        int start = (page - 1) * size;
        int end = Math.min(start + size, records.size());
        PageDTO<BorrowDTO> result = new PageDTO<>();
        result.setRecords(start < records.size() ? records.subList(start, end) : records);
        result.setTotal(records.size());
        result.setPage(page);
        result.setSize(size);
        return result;
    }
}

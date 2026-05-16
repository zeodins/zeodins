package com.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.entity.Book;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface BookMapper extends BaseMapper<Book> {

    @Select("SELECT b.*, (SELECT COUNT(*) FROM borrow_record br WHERE br.book_id = b.id) AS borrow_count " +
            "FROM book b WHERE b.status = 1 ORDER BY borrow_count DESC LIMIT 10")
    List<Book> selectTopBooks();
}

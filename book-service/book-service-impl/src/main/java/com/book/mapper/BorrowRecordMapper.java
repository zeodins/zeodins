package com.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.entity.BorrowRecord;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    @Select("SELECT br.*, b.title AS book_title FROM borrow_record br " +
            "LEFT JOIN book b ON br.book_id = b.id ORDER BY br.borrow_time DESC")
    List<Map<String, Object>> selectRecordsWithBook();
}

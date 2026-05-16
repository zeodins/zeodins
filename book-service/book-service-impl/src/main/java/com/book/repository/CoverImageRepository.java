package com.book.repository;

import com.book.entity.CoverImage;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface CoverImageRepository extends MongoRepository<CoverImage, String> {
    List<CoverImage> findByBookId(Long bookId);
    List<CoverImage> findByAuditStatusOrderByUploadTimeDesc(Integer auditStatus);
    long countByUploadUserIdAndUploadTimeBetween(Long userId, java.time.LocalDateTime start, java.time.LocalDateTime end);
    CoverImage findByBookIdAndAuditStatus(Long bookId, Integer auditStatus);
}

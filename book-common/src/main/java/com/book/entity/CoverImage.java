package com.book.entity;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

@Data
@Document("cover_image")
public class CoverImage {
    @Id
    private String id;
    private String fileName;
    private Long fileSize;
    private String contentType;
    private byte[] data;
    private Long bookId;
    private Integer auditStatus; // 0-待审核 1-审核通过 2-审核拒绝
    private Long uploadUserId;
    private LocalDateTime uploadTime;
}

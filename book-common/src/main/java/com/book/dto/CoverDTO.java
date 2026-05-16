package com.book.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CoverDTO {
    private String id;
    private String fileName;
    private Long fileSize;
    private Long bookId;
    private String bookTitle;
    private Integer auditStatus;
    private LocalDateTime uploadTime;
}

package com.book.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class BorrowDTO {
    private Long id;
    private Long bookId;
    private String bookTitle;
    private String userName;
    private LocalDateTime borrowTime;
    private LocalDateTime returnTime;
    private Integer status;
}

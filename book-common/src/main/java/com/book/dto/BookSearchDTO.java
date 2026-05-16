package com.book.dto;

import lombok.Data;

@Data
public class BookSearchDTO {
    private String keyword;
    private Long categoryId;
    private Integer status;
    private Integer page = 1;
    private Integer size = 10;
}

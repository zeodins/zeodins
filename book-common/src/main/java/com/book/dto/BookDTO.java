package com.book.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class BookDTO {
    private Long id;
    private String title;
    private String author;
    private String isbn;
    private Long categoryId;
    private String categoryName;
    private String publisher;
    private LocalDate publishDate;
    private BigDecimal price;
    private Integer stock;
    private String description;
    private Integer status;
    private String coverImageId;
    private String coverUrl;
}

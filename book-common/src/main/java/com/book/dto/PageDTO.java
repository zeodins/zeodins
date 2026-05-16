package com.book.dto;

import lombok.Data;
import java.util.List;

@Data
public class PageDTO<T> {
    private List<T> records;
    private long total;
    private long page;
    private long size;
}

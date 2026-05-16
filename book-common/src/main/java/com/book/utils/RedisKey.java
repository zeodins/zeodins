package com.book.utils;

public class RedisKey {
    public static final String BOOK_PREFIX = "book:";
    public static final String BOOK_LIST_PREFIX = "book:list:";
    public static final String CATEGORY_LIST = "category:list";
    public static final String BOOK_TOP = "book:top";

    public static String bookKey(Long id) {
        return BOOK_PREFIX + id;
    }

    public static String bookListKey(int page, int size) {
        return BOOK_LIST_PREFIX + page + ":" + size;
    }
}

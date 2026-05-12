package com.cinema.common.util;

public class PageUtil {

    private static final int DEFAULT_PAGE_NUM = 1;
    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 50;

    private PageUtil() {
    }

    public static int normalizePageNum(Integer pageNum) {
        return pageNum == null || pageNum < 1 ? DEFAULT_PAGE_NUM : pageNum;
    }

    public static int normalizePageSize(Integer pageSize) {
        int normalized = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : pageSize;
        return Math.min(normalized, MAX_PAGE_SIZE);
    }
}

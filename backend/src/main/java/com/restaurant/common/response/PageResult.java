package com.restaurant.common.response;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.List;

/**
 * 分页查询结果封装类
 * 用于封装分页查询的返回值，包含总数、页码和列表数据
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PageResult<T> {

    /** 总记录数 */
    private long total;

    /** 总页数 */
    private int pages;

    /** 当前页的数据列表 */
    private List<T> list;

    /** 当前页码（从 1 开始） */
    private int currentPage;

    /** 每页显示条数 */
    private int pageSize;

    /**
     * 创建分页结果
     * @param total 总记录数
     * @param currentPage 当前页码
     * @param pageSize 每页大小
     * @param list 当前页数据列表
     */
    public static <T> PageResult<T> of(long total, int currentPage, int pageSize, List<T> list) {
        int pages = (int) Math.ceil((double) total / pageSize);
        return new PageResult<>(total, pages, list, currentPage, pageSize);
    }
}
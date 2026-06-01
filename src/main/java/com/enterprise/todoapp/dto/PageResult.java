package com.enterprise.todoapp.dto;

import java.util.Collections;
import java.util.List;

/**
 * Generic pagination wrapper.
 */
public class PageResult<T> {

    private final List<T> items;
    private final int page;
    private final int size;
    private final long totalItems;

    public PageResult(List<T> items, int page, int size, long totalItems) {
        this.items = items == null ? Collections.emptyList() : Collections.unmodifiableList(items);
        this.page = page;
        this.size = size;
        this.totalItems = totalItems;
    }

    public List<T> getItems() {
        return items;
    }

    public int getPage() {
        return page;
    }

    public int getSize() {
        return size;
    }

    public long getTotalItems() {
        return totalItems;
    }

    public long getTotalPages() {
        return size <= 0 ? 1 : Math.max(1, (long) Math.ceil((double) totalItems / size));
    }
}

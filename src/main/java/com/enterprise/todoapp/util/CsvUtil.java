package com.enterprise.todoapp.util;

import com.enterprise.todoapp.model.Todo;

import java.util.List;

/**
 * Builds downloadable CSV content for task export.
 */
public final class CsvUtil {

    private CsvUtil() {
    }

    public static String buildTodoCsv(List<Todo> todos) {
        StringBuilder builder = new StringBuilder();
        builder.append("ID,Title,Category,Priority,Status,Due Date,Description\n");
        for (Todo todo : todos) {
            builder.append(todo.getId()).append(',')
                    .append(quote(todo.getTitle())).append(',')
                    .append(quote(todo.getCategoryName())).append(',')
                    .append(quote(todo.getPriority())).append(',')
                    .append(quote(todo.getStatus())).append(',')
                    .append(quote(todo.getDueDate() == null ? "" : todo.getDueDate().toString())).append(',')
                    .append(quote(todo.getDescription())).append('\n');
        }
        return builder.toString();
    }

    private static String quote(String value) {
        if (value == null) {
            return "";
        }
        String sanitized = value.replace("\"", "\"\"");
        return '"' + sanitized + '"';
    }
}

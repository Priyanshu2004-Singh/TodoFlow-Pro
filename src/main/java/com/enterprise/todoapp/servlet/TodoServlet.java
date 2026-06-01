package com.enterprise.todoapp.servlet;

import com.enterprise.todoapp.dto.PageResult;
import com.enterprise.todoapp.dto.TodoFilter;
import com.enterprise.todoapp.model.Todo;
import com.enterprise.todoapp.model.User;
import com.enterprise.todoapp.service.CategoryService;
import com.enterprise.todoapp.service.TodoService;
import com.enterprise.todoapp.util.CsrfUtil;
import com.enterprise.todoapp.util.SessionUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Todo CRUD, filtering, CSV export, and AJAX search endpoints.
 */
@WebServlet({"/todos", "/todos/*"})
public class TodoServlet extends BaseServlet {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private final TodoService todoService = new TodoService();
    private final CategoryService categoryService = new CategoryService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }

        String pathInfo = request.getPathInfo();
        try {
            if ("/new".equals(pathInfo)) {
                request.setAttribute("categories", categoryService.getCategories(user.getId()));
                request.setAttribute("csrfToken", CsrfUtil.ensureToken(request.getSession(true)));
                forward(request, response, "/WEB-INF/views/todo/add-todo.jsp");
                return;
            }
            if ("/edit".equals(pathInfo)) {
                int todoId = parseId(request.getParameter("id"));
                Todo todo = todoService.getTodo(user.getId(), todoId);
                if (todo == null) {
                    SessionUtil.setFlashError(request, "Todo not found.");
                    redirect(response, request, "/todos");
                    return;
                }
                request.setAttribute("todo", todo);
                request.setAttribute("categories", categoryService.getCategories(user.getId()));
                forward(request, response, "/WEB-INF/views/todo/edit-todo.jsp");
                return;
            }
            if ("/export".equals(pathInfo)) {
                exportCsv(user.getId(), response);
                return;
            }
            if ("/search".equals(pathInfo)) {
                writeSearchResults(user.getId(), request, response);
                return;
            }

            TodoFilter filter = buildFilter(request);
            PageResult<Todo> pageResult = todoService.listTodos(user.getId(), filter);
            request.setAttribute("pageResult", pageResult);
            request.setAttribute("categories", categoryService.getCategories(user.getId()));
            request.setAttribute("filter", filter);
            forward(request, response, "/WEB-INF/views/todo/todo-list.jsp");
        } catch (SQLException exception) {
            throw new ServletException("Unable to load todo page", exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (!CsrfUtil.isValid(request)) {
            SessionUtil.setFlashError(request, "Security token validation failed.");
            redirect(response, request, "/todos");
            return;
        }

        User user = currentUser(request);
        if (user == null) {
            redirect(response, request, "/login");
            return;
        }

        String action = request.getParameter("action");
        try {
            if ("create".equalsIgnoreCase(action)) {
                todoService.createTodo(user.getId(), parseInteger(request.getParameter("categoryId")), request.getParameter("title"), request.getParameter("description"), request.getParameter("priority"), parseDate(request.getParameter("dueDate")));
                SessionUtil.setFlashSuccess(request, "Todo created successfully.");
            } else if ("update".equalsIgnoreCase(action)) {
                todoService.updateTodo(user.getId(), parseId(request.getParameter("id")), parseInteger(request.getParameter("categoryId")), request.getParameter("title"), request.getParameter("description"), request.getParameter("priority"), request.getParameter("status"), parseDate(request.getParameter("dueDate")));
                SessionUtil.setFlashSuccess(request, "Todo updated successfully.");
            } else if ("delete".equalsIgnoreCase(action)) {
                todoService.deleteTodo(user.getId(), parseId(request.getParameter("id")));
                SessionUtil.setFlashSuccess(request, "Todo deleted successfully.");
            } else if ("complete".equalsIgnoreCase(action)) {
                todoService.markComplete(user.getId(), parseId(request.getParameter("id")));
                SessionUtil.setFlashSuccess(request, "Todo marked complete.");
            } else if ("incomplete".equalsIgnoreCase(action)) {
                todoService.markIncomplete(user.getId(), parseId(request.getParameter("id")));
                SessionUtil.setFlashSuccess(request, "Todo marked incomplete.");
            }
            redirect(response, request, "/todos");
        } catch (IllegalArgumentException exception) {
            SessionUtil.setFlashError(request, exception.getMessage());
            redirect(response, request, "/todos");
        } catch (SQLException exception) {
            throw new ServletException("Unable to process todo", exception);
        }
    }

    private TodoFilter buildFilter(HttpServletRequest request) {
        TodoFilter filter = new TodoFilter();
        filter.setSearch(request.getParameter("search"));
        filter.setStatus(request.getParameter("status"));
        filter.setPriority(request.getParameter("priority"));
        filter.setCategoryId(parseInteger(request.getParameter("categoryId")));
        filter.setSortBy(request.getParameter("sortBy"));
        filter.setSortDirection(request.getParameter("sortDirection"));
        filter.setPage(parseIntegerOrDefault(request.getParameter("page"), 1));
        filter.setSize(parseIntegerOrDefault(request.getParameter("size"), 10));
        return filter;
    }

    private void exportCsv(int userId, HttpServletResponse response) throws IOException, SQLException {
        String csv = todoService.exportTodosToCsv(userId);
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=tasks.csv");
        response.getWriter().write(csv);
    }

    private void writeSearchResults(int userId, HttpServletRequest request, HttpServletResponse response) throws IOException, SQLException {
        TodoFilter filter = new TodoFilter();
        filter.setSearch(request.getParameter("q"));
        filter.setSize(8);
        List<Todo> todos = todoService.listTodos(userId, filter).getItems();
        response.setContentType("application/json");
        Map<String, Object> payload = new HashMap<>();
        payload.put("items", todos);
        response.getWriter().write(OBJECT_MAPPER.writeValueAsString(payload));
    }

    private Integer parseInteger(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return Integer.parseInt(value);
    }

    private int parseIntegerOrDefault(String value, int defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(value);
    }

    private int parseId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing identifier.");
        }
        return Integer.parseInt(value);
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return LocalDate.parse(value);
    }
}

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Todo List" />
<c:set var="activeNav" value="todos" />
<%@ include file="/WEB-INF/views/common/app-header.jspf" %>

<div class="glass-card p-4 mb-4">
    <form class="row g-3 align-items-end" method="get" action="${pageContext.request.contextPath}/todos">
        <div class="col-md-4">
            <label class="form-label">Search</label>
            <input type="text" class="form-control" name="search" value="${filter.search}" id="todoSearch" placeholder="Search tasks...">
            <div id="ajaxSearchResults" class="ajax-results mt-2"></div>
        </div>
        <div class="col-md-2">
            <label class="form-label">Status</label>
            <select class="form-select" name="status">
                <option value="">All</option>
                <option value="PENDING" ${filter.status eq 'PENDING' ? 'selected' : ''}>Pending</option>
                <option value="COMPLETED" ${filter.status eq 'COMPLETED' ? 'selected' : ''}>Completed</option>
            </select>
        </div>
        <div class="col-md-2">
            <label class="form-label">Priority</label>
            <select class="form-select" name="priority">
                <option value="">All</option>
                <option value="LOW" ${filter.priority eq 'LOW' ? 'selected' : ''}>Low</option>
                <option value="MEDIUM" ${filter.priority eq 'MEDIUM' ? 'selected' : ''}>Medium</option>
                <option value="HIGH" ${filter.priority eq 'HIGH' ? 'selected' : ''}>High</option>
            </select>
        </div>
        <div class="col-md-2">
            <label class="form-label">Sort By</label>
            <select class="form-select" name="sortBy">
                <option value="created_at">Date</option>
                <option value="priority" ${filter.sortBy eq 'priority' ? 'selected' : ''}>Priority</option>
                <option value="due_date" ${filter.sortBy eq 'due_date' ? 'selected' : ''}>Due Date</option>
                <option value="title" ${filter.sortBy eq 'title' ? 'selected' : ''}>Title</option>
            </select>
        </div>
        <div class="col-md-1">
            <label class="form-label">Dir</label>
            <select class="form-select" name="sortDirection">
                <option value="DESC" ${filter.sortDirection eq 'DESC' ? 'selected' : ''}>Desc</option>
                <option value="ASC" ${filter.sortDirection eq 'ASC' ? 'selected' : ''}>Asc</option>
            </select>
        </div>
        <div class="col-md-1 d-grid gap-2">
            <button class="btn btn-primary" type="submit"><i class="fa-solid fa-filter"></i></button>
        </div>
    </form>
</div>

<div class="d-flex justify-content-between align-items-center mb-3">
    <div class="text-muted">Showing <c:out value="${pageResult.items.size()}" /> of <c:out value="${pageResult.totalItems}" /> tasks</div>
    <div class="d-flex gap-2">
        <button class="btn btn-outline-primary" data-bs-toggle="modal" data-bs-target="#categoryModal" type="button"><i class="fa-solid fa-folder-plus me-1"></i>Category</button>
        <a class="btn btn-outline-secondary" href="${pageContext.request.contextPath}/todos/export"><i class="fa-solid fa-file-csv me-1"></i>Export CSV</a>
        <a class="btn btn-primary" href="${pageContext.request.contextPath}/todos/new"><i class="fa-solid fa-plus me-1"></i>Add Todo</a>
    </div>
</div>

<div class="glass-card p-0 overflow-hidden mb-4">
    <div class="table-responsive">
        <table class="table table-hover align-middle mb-0">
            <thead class="table-light">
            <tr>
                <th>Task</th>
                <th>Category</th>
                <th>Priority</th>
                <th>Status</th>
                <th>Due Date</th>
                <th class="text-end">Actions</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach items="${pageResult.items}" var="todo">
                <tr>
                    <td>
                        <div class="fw-semibold"><c:out value="${todo.title}" /></div>
                        <div class="text-muted small text-truncate" style="max-width: 320px;"><c:out value="${todo.description}" /></div>
                    </td>
                    <td><c:out value="${todo.categoryName}" /></td>
                    <td><span class="badge priority-badge priority-${fn:toLowerCase(todo.priority)}"><c:out value="${todo.priority}" /></span></td>
                    <td><span class="badge ${todo.completed ? 'text-bg-success' : 'text-bg-warning'}"><c:out value="${todo.status}" /></span></td>
                    <td><c:out value="${todo.dueDate}" /></td>
                    <td class="text-end">
                        <div class="btn-group btn-group-sm">
                            <a href="${pageContext.request.contextPath}/todos/edit?id=${todo.id}" class="btn btn-outline-primary">Edit</a>
                            <form method="post" action="${pageContext.request.contextPath}/todos" class="d-inline">
                                <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                                <input type="hidden" name="action" value="${todo.completed ? 'incomplete' : 'complete'}">
                                <input type="hidden" name="id" value="${todo.id}">
                                <button class="btn btn-outline-success" type="submit">${todo.completed ? 'Mark Pending' : 'Complete'}</button>
                            </form>
                            <form method="post" action="${pageContext.request.contextPath}/todos" class="d-inline" onsubmit="return confirm('Delete this todo?');">
                                <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="id" value="${todo.id}">
                                <button class="btn btn-outline-danger" type="submit">Delete</button>
                            </form>
                        </div>
                    </td>
                </tr>
            </c:forEach>
            </tbody>
        </table>
    </div>
</div>

<div class="d-flex justify-content-between align-items-center">
    <div class="text-muted small">Page <c:out value="${pageResult.page}" /> of <c:out value="${pageResult.totalPages}" /></div>
    <nav>
        <ul class="pagination pagination-sm mb-0">
            <c:forEach begin="1" end="${pageResult.totalPages}" var="pageNumber">
                <li class="page-item ${pageNumber eq pageResult.page ? 'active' : ''}">
                    <a class="page-link" href="${pageContext.request.contextPath}/todos?page=${pageNumber}&search=${fn:escapeXml(filter.search)}&status=${filter.status}&priority=${filter.priority}&sortBy=${filter.sortBy}&sortDirection=${filter.sortDirection}">${pageNumber}</a>
                </li>
            </c:forEach>
        </ul>
    </nav>
</div>

<div class="modal fade" id="categoryModal" tabindex="-1" aria-hidden="true">
    <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content glass-card">
            <div class="modal-header border-0">
                <h5 class="modal-title fw-bold">Create Category</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
            </div>
            <div class="modal-body">
                <form method="post" action="${pageContext.request.contextPath}/categories" class="row g-3">
                    <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                    <input type="hidden" name="action" value="create">
                    <div class="col-12">
                        <label class="form-label">Name</label>
                        <input type="text" class="form-control" name="name" required>
                    </div>
                    <div class="col-12">
                        <label class="form-label">Description</label>
                        <textarea class="form-control" name="description" rows="3"></textarea>
                    </div>
                    <div class="col-12 d-flex justify-content-end gap-2">
                        <button type="button" class="btn btn-outline-secondary" data-bs-dismiss="modal">Cancel</button>
                        <button type="submit" class="btn btn-primary">Save Category</button>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/app-footer.jspf" %>

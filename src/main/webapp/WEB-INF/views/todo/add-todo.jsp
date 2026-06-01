<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Add Todo" />
<c:set var="activeNav" value="todos" />
<%@ include file="/WEB-INF/views/common/app-header.jspf" %>

<div class="row justify-content-center">
    <div class="col-xl-8">
        <div class="glass-card p-4 p-md-5">
            <form method="post" action="${pageContext.request.contextPath}/todos" class="row g-3">
                <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                <input type="hidden" name="action" value="create">
                <div class="col-md-8">
                    <label class="form-label">Title</label>
                    <input type="text" class="form-control" name="title" required>
                </div>
                <div class="col-md-4">
                    <label class="form-label">Priority</label>
                    <select class="form-select" name="priority">
                        <option value="LOW">Low</option>
                        <option value="MEDIUM" selected>Medium</option>
                        <option value="HIGH">High</option>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Category</label>
                    <select class="form-select" name="categoryId">
                        <option value="">Select category</option>
                        <c:forEach items="${categories}" var="category">
                            <option value="${category.id}"><c:out value="${category.name}" /></option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Due Date</label>
                    <input type="date" class="form-control" name="dueDate">
                </div>
                <div class="col-12">
                    <label class="form-label">Description</label>
                    <textarea class="form-control" name="description" rows="5"></textarea>
                </div>
                <div class="col-12 d-flex justify-content-end gap-2">
                    <a href="${pageContext.request.contextPath}/todos" class="btn btn-outline-secondary">Cancel</a>
                    <button type="submit" class="btn btn-primary">Save Todo</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/app-footer.jspf" %>

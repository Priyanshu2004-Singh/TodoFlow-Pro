<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Admin Dashboard" />
<c:set var="activeNav" value="admin" />
<%@ include file="/WEB-INF/views/common/app-header.jspf" %>

<div class="row g-4 mb-4">
    <div class="col-md-6 col-xl-3"><div class="stat-card glass-card"><div class="stat-icon bg-primary-soft"><i class="fa-solid fa-users"></i></div><div><div class="stat-label">Total Users</div><div class="stat-value"><c:out value="${adminStats.totalUsers}" /></div></div></div></div>
    <div class="col-md-6 col-xl-3"><div class="stat-card glass-card"><div class="stat-icon bg-success-soft"><i class="fa-solid fa-user-check"></i></div><div><div class="stat-label">Active Users</div><div class="stat-value"><c:out value="${adminStats.activeUsers}" /></div></div></div></div>
    <div class="col-md-6 col-xl-3"><div class="stat-card glass-card"><div class="stat-icon bg-warning-soft"><i class="fa-solid fa-list-check"></i></div><div><div class="stat-label">Total Tasks</div><div class="stat-value"><c:out value="${adminStats.totalTasks}" /></div></div></div></div>
    <div class="col-md-6 col-xl-3"><div class="stat-card glass-card"><div class="stat-icon bg-danger-soft"><i class="fa-solid fa-circle-exclamation"></i></div><div><div class="stat-label">Pending</div><div class="stat-value"><c:out value="${adminStats.pendingTasks}" /></div></div></div></div>
</div>

<div class="row g-4">
    <div class="col-xl-7">
        <div class="glass-card p-4 h-100">
            <h2 class="section-title mb-3">User Accounts</h2>
            <div class="table-responsive">
                <table class="table align-middle">
                    <thead>
                    <tr><th>Name</th><th>Username</th><th>Email</th><th>Role</th><th>Status</th><th class="text-end">Action</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${adminStats.users}" var="user">
                        <tr>
                            <td><c:out value="${user.fullName}" /></td>
                            <td><c:out value="${user.username}" /></td>
                            <td><c:out value="${user.email}" /></td>
                            <td><span class="badge text-bg-dark"><c:out value="${user.roleName}" /></span></td>
                            <td><span class="badge ${user.active ? 'text-bg-success' : 'text-bg-secondary'}"><c:out value="${user.active ? 'Active' : 'Disabled'}" /></span></td>
                            <td class="text-end">
                                <c:if test="${user.id ne sessionScope.currentUser.id}">
                                    <form method="post" action="${pageContext.request.contextPath}/admin/delete-user" onsubmit="return confirm('Delete this user?');" class="d-inline">
                                        <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                                        <input type="hidden" name="id" value="${user.id}">
                                        <button class="btn btn-outline-danger btn-sm" type="submit">Delete</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-xl-5">
        <div class="glass-card p-4 h-100">
            <h2 class="section-title mb-3">System Activity</h2>
            <div class="activity-list">
                <c:forEach items="${adminStats.recentActivities}" var="activity">
                    <div class="activity-item">
                        <div class="activity-badge"><i class="fa-solid fa-clipboard-list"></i></div>
                        <div>
                            <div class="fw-semibold"><c:out value="${activity.actionType}" /> <c:out value="${activity.entityType}" /></div>
                            <div class="text-muted small"><c:out value="${activity.details}" /></div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/app-footer.jspf" %>

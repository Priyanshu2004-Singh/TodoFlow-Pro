<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Dashboard" />
<c:set var="activeNav" value="dashboard" />
<%@ include file="/WEB-INF/views/common/app-header.jspf" %>

<div class="row g-4 mb-4">
    <div class="col-md-6 col-xl-3">
        <div class="stat-card glass-card">
            <div class="stat-icon bg-primary-soft"><i class="fa-solid fa-list-check"></i></div>
            <div>
                <div class="stat-label">Total Tasks</div>
                <div class="stat-value"><c:out value="${stats.totalTasks}" /></div>
            </div>
        </div>
    </div>
    <div class="col-md-6 col-xl-3">
        <div class="stat-card glass-card">
            <div class="stat-icon bg-success-soft"><i class="fa-solid fa-circle-check"></i></div>
            <div>
                <div class="stat-label">Completed</div>
                <div class="stat-value"><c:out value="${stats.completedTasks}" /></div>
            </div>
        </div>
    </div>
    <div class="col-md-6 col-xl-3">
        <div class="stat-card glass-card">
            <div class="stat-icon bg-warning-soft"><i class="fa-solid fa-hourglass-half"></i></div>
            <div>
                <div class="stat-label">Pending</div>
                <div class="stat-value"><c:out value="${stats.pendingTasks}" /></div>
            </div>
        </div>
    </div>
    <div class="col-md-6 col-xl-3">
        <div class="stat-card glass-card">
            <div class="stat-icon bg-danger-soft"><i class="fa-solid fa-triangle-exclamation"></i></div>
            <div>
                <div class="stat-label">Overdue</div>
                <div class="stat-value"><c:out value="${stats.overdueTasks}" /></div>
            </div>
        </div>
    </div>
</div>

<div class="row g-4 mb-4">
    <div class="col-xl-8">
        <div class="glass-card p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h2 class="section-title mb-1">Completion Overview</h2>
                    <p class="text-muted mb-0">Your productivity at a glance.</p>
                </div>
                <div class="progress-ring" style="--progress:${stats.completionPercentage}%">
                    <span><c:out value="${stats.completionPercentage}" />%</span>
                </div>
            </div>
            <canvas id="priorityChart" height="130"></canvas>
        </div>
    </div>
    <div class="col-xl-4">
        <div class="glass-card p-4 h-100">
            <h2 class="section-title mb-3">Recent Activity</h2>
            <div class="activity-list">
                <c:forEach items="${stats.recentActivities}" var="activity">
                    <div class="activity-item">
                        <div class="activity-badge"><i class="fa-solid fa-bolt"></i></div>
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

<div class="row g-4">
    <div class="col-xl-7">
        <div class="glass-card p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h2 class="section-title mb-0">Recent Tasks</h2>
                <a href="${pageContext.request.contextPath}/todos" class="btn btn-sm btn-outline-primary">View all</a>
            </div>
            <div class="table-responsive">
                <table class="table align-middle table-hover">
                    <thead>
                    <tr>
                        <th>Task</th>
                        <th>Priority</th>
                        <th>Status</th>
                        <th>Due</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${stats.recentTodos}" var="todo">
                        <tr>
                            <td>
                                <div class="fw-semibold"><c:out value="${todo.title}" /></div>
                                <div class="text-muted small"><c:out value="${todo.categoryName}" /></div>
                            </td>
                            <td><span class="badge priority-badge priority-${fn:toLowerCase(todo.priority)}"><c:out value="${todo.priority}" /></span></td>
                            <td><span class="badge ${todo.completed ? 'text-bg-success' : 'text-bg-warning'}"><c:out value="${todo.status}" /></span></td>
                            <td><c:out value="${todo.dueDate}" /></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-xl-5">
        <div class="glass-card p-4 h-100">
            <div class="d-flex justify-content-between align-items-center mb-3">
                <h2 class="section-title mb-0">Task Summary</h2>
                <a href="${pageContext.request.contextPath}/todos/new" class="btn btn-sm btn-primary">Add Task</a>
            </div>
            <div class="summary-grid">
                <div class="summary-chip"><i class="fa-solid fa-circle-notch"></i> <c:out value="${stats.totalTasks}" /> tasks</div>
                <div class="summary-chip"><i class="fa-solid fa-check"></i> <c:out value="${stats.completedTasks}" /> done</div>
                <div class="summary-chip"><i class="fa-solid fa-clock"></i> <c:out value="${stats.pendingTasks}" /> pending</div>
                <div class="summary-chip"><i class="fa-solid fa-triangle-exclamation"></i> <c:out value="${stats.overdueTasks}" /> overdue</div>
            </div>
        </div>
    </div>
</div>

<script>
    window.todoChartData = {
        labels: ['Low', 'Medium', 'High'],
        values: [${priorityCounts[0]}, ${priorityCounts[1]}, ${priorityCounts[2]}]
    };
</script>
<%@ include file="/WEB-INF/views/common/app-footer.jspf" %>

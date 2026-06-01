<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Profile" />
<c:set var="activeNav" value="profile" />
<%@ include file="/WEB-INF/views/common/app-header.jspf" %>

<div class="row g-4">
    <div class="col-lg-6">
        <div class="glass-card p-4 p-md-5 h-100">
            <h2 class="section-title mb-3">Profile Details</h2>
            <form method="post" action="${pageContext.request.contextPath}/profile" class="row g-3">
                <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                <input type="hidden" name="action" value="update-profile">
                <div class="col-12">
                    <label class="form-label">Full Name</label>
                    <input type="text" class="form-control" name="fullName" value="${profileUser.fullName}" required>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Username</label>
                    <input type="text" class="form-control" name="username" value="${profileUser.username}" required>
                </div>
                <div class="col-md-6">
                    <label class="form-label">Email</label>
                    <input type="email" class="form-control" name="email" value="${profileUser.email}" required>
                </div>
                <div class="col-12">
                    <button class="btn btn-primary" type="submit">Save Profile</button>
                </div>
            </form>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="glass-card p-4 p-md-5 h-100">
            <h2 class="section-title mb-3">Change Password</h2>
            <form method="post" action="${pageContext.request.contextPath}/profile" class="row g-3">
                <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                <input type="hidden" name="action" value="change-password">
                <div class="col-12">
                    <label class="form-label">Current Password</label>
                    <input type="password" class="form-control" name="currentPassword" required>
                </div>
                <div class="col-12">
                    <label class="form-label">New Password</label>
                    <input type="password" class="form-control" name="newPassword" required>
                </div>
                <div class="col-12">
                    <label class="form-label">Confirm Password</label>
                    <input type="password" class="form-control" name="confirmPassword" required>
                </div>
                <div class="col-12">
                    <button class="btn btn-outline-primary" type="submit">Update Password</button>
                </div>
            </form>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/app-footer.jspf" %>

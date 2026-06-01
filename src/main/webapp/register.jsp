<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="Register" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register | TodoFlow Pro</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Manrope:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.2/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <script>
        (function () {
            var theme = localStorage.getItem('todo-theme') || 'light';
            document.documentElement.setAttribute('data-theme', theme);
        })();
    </script>
</head>
<body class="auth-body">
<div class="auth-background"></div>
<div class="auth-shell container">
    <div class="row align-items-center min-vh-100 justify-content-center py-5">
        <div class="col-12 col-lg-10 col-xl-9">
            <div class="row g-0 auth-card glass-card overflow-hidden shadow-xl">
                <div class="col-lg-5 auth-hero p-5 d-none d-lg-flex flex-column justify-content-between">
                    <div>
                        <div class="auth-logo mb-4"><i class="fa-solid fa-user-plus"></i></div>
                        <h2 class="display-6 fw-bold">Build your task operating system.</h2>
                        <p class="lead opacity-75">Create a workspace account and start tracking delivery, priorities, and team velocity.</p>
                    </div>
                    <div class="auth-stats">
                        <div><span>BCrypt</span><small>password hashing</small></div>
                        <div><span>SQL Server</span><small>enterprise database</small></div>
                        <div><span>Tomcat</span><small>ready to deploy</small></div>
                    </div>
                </div>
                <div class="col-lg-7 p-4 p-md-5 auth-form-panel">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h1 class="h3 fw-bold mb-1">Create account</h1>
                            <p class="text-muted mb-0">Register a new user profile.</p>
                        </div>
                        <button class="btn btn-ghost" id="themeToggleAuth" type="button"><i class="fa-solid fa-moon"></i></button>
                    </div>
                    <c:if test="${not empty flashError}">
                        <div class="alert alert-danger"><c:out value="${flashError}" /></div>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/register" method="post" class="row g-3 needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                        <div class="col-md-6">
                            <label class="form-label">Full Name</label>
                            <input type="text" class="form-control" name="fullName" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Username</label>
                            <input type="text" class="form-control" name="username" required>
                        </div>
                        <div class="col-12">
                            <label class="form-label">Email</label>
                            <input type="email" class="form-control" name="email" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Password</label>
                            <input type="password" class="form-control" name="password" required>
                        </div>
                        <div class="col-md-6">
                            <label class="form-label">Confirm Password</label>
                            <input type="password" class="form-control" name="confirmPassword" required>
                        </div>
                        <div class="col-12 d-grid">
                            <button class="btn btn-primary btn-lg" type="submit">Create account</button>
                        </div>
                    </form>
                    <div class="mt-4 text-center">
                        <span class="text-muted">Already have an account?</span>
                        <a href="${pageContext.request.contextPath}/login" class="link-primary text-decoration-none">Sign in</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
<script src="${pageContext.request.contextPath}/assets/js/app.js"></script>
</body>
</html>

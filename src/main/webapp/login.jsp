<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="pageTitle" value="Login" />
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login | TodoFlow Pro</title>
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
                <div class="col-lg-6 auth-hero p-5 d-none d-lg-flex flex-column justify-content-between">
                    <div>
                        <div class="auth-logo mb-4"><i class="fa-solid fa-layer-group"></i></div>
                        <h2 class="display-6 fw-bold">Stay ahead of every task.</h2>
                        <p class="lead opacity-75">Track work, manage teams, and keep your delivery cadence visible in one place.</p>
                    </div>
                    <div class="auth-stats">
                        <div><span>99.9%</span><small>uptime ready</small></div>
                        <div><span>Fast</span><small>JWT-free session auth</small></div>
                        <div><span>Secure</span><small>BCrypt + CSRF</small></div>
                    </div>
                </div>
                <div class="col-lg-6 p-4 p-md-5 auth-form-panel">
                    <div class="d-flex justify-content-between align-items-center mb-4">
                        <div>
                            <h1 class="h3 fw-bold mb-1">Welcome back</h1>
                            <p class="text-muted mb-0">Sign in to your workspace.</p>
                        </div>
                        <button class="btn btn-ghost" id="themeToggleAuth" type="button"><i class="fa-solid fa-moon"></i></button>
                    </div>
                    <c:if test="${not empty flashSuccess}">
                        <div class="alert alert-success"><c:out value="${flashSuccess}" /></div>
                    </c:if>
                    <c:if test="${not empty flashError}">
                        <div class="alert alert-danger"><c:out value="${flashError}" /></div>
                    </c:if>
                    <form action="${pageContext.request.contextPath}/login" method="post" class="needs-validation" novalidate>
                        <input type="hidden" name="csrfToken" value="${sessionScope.CSRF_TOKEN}">
                        <div class="mb-3">
                            <label class="form-label">Username or Email</label>
                            <input type="text" class="form-control form-control-lg" name="loginId" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Password</label>
                            <div class="input-group input-group-lg">
                                <input type="password" class="form-control" name="password" id="loginPassword" required>
                                <button class="btn btn-outline-secondary" type="button" data-toggle-password="#loginPassword">Show</button>
                            </div>
                        </div>
                        <div class="d-flex justify-content-between align-items-center mb-4">
                            <div class="form-check">
                                <input class="form-check-input" type="checkbox" name="rememberMe" id="rememberMe">
                                <label class="form-check-label" for="rememberMe">Remember me</label>
                            </div>
                            <a href="${pageContext.request.contextPath}/register" class="link-primary text-decoration-none">Create account</a>
                        </div>
                        <button class="btn btn-primary btn-lg w-100" type="submit">Login</button>
                    </form>
                    <div class="auth-footnote mt-4">
                        <small class="text-muted">Seeded accounts: admin / Admin@12345 and demo / Demo@12345.</small>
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

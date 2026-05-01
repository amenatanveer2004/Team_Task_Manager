<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Login"/>
    <%@ include file="/WEB-INF/jsp/partials/head.jspf" %>
</head>
<body class="bg-surface">
<div class="auth-wrap">
    <div class="card auth-card shadow-lg border-0">
        <div class="card-body p-4 p-md-5">
            <h1 class="h4 mb-1">Welcome back</h1>
            <p class="text-secondary mb-4">Login to manage projects and tasks.</p>

            <c:if test="${param.signup == '1'}">
                <div class="alert alert-success">Account created. Please login.</div>
            </c:if>
            <c:if test="${param.error != null}">
                <div class="alert alert-danger">Invalid email or password.</div>
            </c:if>
            <c:if test="${param.logout != null}">
                <div class="alert alert-info">Logged out successfully.</div>
            </c:if>

            <form method="post" action="<c:url value='/login'/>" class="vstack gap-3">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <div>
                    <label class="form-label">Email</label>
                    <input class="form-control form-control-lg" type="email" name="username" placeholder="you@company.com" required/>
                </div>
                <div>
                    <label class="form-label">Password</label>
                    <input class="form-control form-control-lg" type="password" name="password" placeholder="********" required/>
                </div>
                <button class="btn btn-primary btn-lg w-100" type="submit">Login</button>
            </form>

            <div class="text-center mt-4">
                <span class="text-secondary">New here?</span>
                <a href="<c:url value='/signup'/>" class="link-primary fw-semibold">Create an account</a>
            </div>
        </div>
    </div>
</div>
<script src="<c:url value='/webjars/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>

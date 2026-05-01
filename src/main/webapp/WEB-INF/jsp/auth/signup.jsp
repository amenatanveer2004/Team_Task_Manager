<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!doctype html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Signup"/>
    <%@ include file="/WEB-INF/jsp/partials/head.jspf" %>
</head>
<body class="bg-surface">
<div class="auth-wrap">
    <div class="card auth-card shadow-lg border-0">
        <div class="card-body p-4 p-md-5">
            <h1 class="h4 mb-1">Create account</h1>
            <p class="text-secondary mb-4">First user becomes Admin automatically.</p>

            <c:if test="${not empty formError}">
                <div class="alert alert-danger"><c:out value="${formError}"/></div>
            </c:if>

            <form:form method="post" action="${pageContext.request.contextPath}/signup" modelAttribute="form" cssClass="vstack gap-3">
                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                <div>
                    <label class="form-label">Name</label>
                    <form:input path="name" cssClass="form-control form-control-lg" placeholder="Your name"/>
                    <form:errors path="name" cssClass="text-danger small"/>
                </div>
                <div>
                    <label class="form-label">Email</label>
                    <form:input path="email" type="email" cssClass="form-control form-control-lg" placeholder="you@company.com"/>
                    <form:errors path="email" cssClass="text-danger small"/>
                </div>
                <div>
                    <label class="form-label">Password</label>
                    <form:password path="password" cssClass="form-control form-control-lg" placeholder="At least 6 characters"/>
                    <form:errors path="password" cssClass="text-danger small"/>
                </div>
                <button class="btn btn-primary btn-lg w-100" type="submit">Create account</button>
            </form:form>

            <div class="text-center mt-4">
                <span class="text-secondary">Already have an account?</span>
                <a href="<c:url value='/login'/>" class="link-primary fw-semibold">Login</a>
            </div>
        </div>
    </div>
</div>
<script src="<c:url value='/webjars/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>


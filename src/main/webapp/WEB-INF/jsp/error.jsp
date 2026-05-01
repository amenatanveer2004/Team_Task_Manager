<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="${errorTitle != null ? errorTitle : 'Error'}"/>
    <%@ include file="/WEB-INF/jsp/partials/head.jspf" %>
</head>
<body class="bg-surface">
<%@ include file="/WEB-INF/jsp/partials/nav.jspf" %>
<div class="container py-5">
    <div class="card shadow-sm border-0">
        <div class="card-body p-4">
            <h1 class="h4"><c:out value="${errorTitle != null ? errorTitle : 'Something went wrong'}"/></h1>
            <p class="text-secondary mb-0"><c:out value="${errorMessage != null ? errorMessage : 'Please try again.'}"/></p>
        </div>
    </div>
</div>
<script src="<c:url value='/webjars/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>


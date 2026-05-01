<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<!doctype html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Dashboard"/>
    <%@ include file="/WEB-INF/jsp/partials/head.jspf" %>
</head>
<body class="bg-surface">
<%@ include file="/WEB-INF/jsp/partials/nav.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-4">
        <div>
            <h1 class="h3 mb-1">Dashboard</h1>
            <p class="text-secondary mb-0">Your assigned tasks, progress, and overdue items.</p>
        </div>
        <a class="btn btn-outline-primary" href="<c:url value='/projects'/>">Go to Projects</a>
    </div>

    <div class="row g-3 mb-4">
        <div class="col-md-4">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <div class="text-secondary small">To Do</div>
                    <div class="display-6 fw-semibold"><c:out value="${countTodo}"/></div>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <div class="text-secondary small">In Progress</div>
                    <div class="display-6 fw-semibold"><c:out value="${countInProgress}"/></div>
                </div>
            </div>
        </div>
        <div class="col-md-4">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <div class="text-secondary small">Done</div>
                    <div class="display-6 fw-semibold"><c:out value="${countDone}"/></div>
                </div>
            </div>
        </div>
    </div>

    <c:if test="${not empty overdue}">
        <div class="alert alert-warning border-0 shadow-sm">
            <div class="fw-semibold mb-1">Overdue</div>
            <div class="small text-secondary">These tasks are past due and not marked done.</div>
        </div>
    </c:if>

    <div class="row g-3">
        <div class="col-lg-7">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <h2 class="h5 mb-0">My Tasks</h2>
                    </div>
                    <div class="table-responsive">
                        <table class="table table-sm align-middle">
                            <thead>
                            <tr class="text-secondary">
                                <th>Title</th>
                                <th>Status</th>
                                <th>Due</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="t" items="${myTasks}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${t.title}"/></td>
                                    <td><span class="badge text-bg-light border"><c:out value="${t.status}"/></span></td>
                                    <td><c:out value="${t.dueDate}"/></td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty myTasks}">
                                <tr>
                                    <td colspan="3" class="text-secondary">No assigned tasks yet.</td>
                                </tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
        <div class="col-lg-5">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <h2 class="h5">Overdue Tasks</h2>
                    <div class="vstack gap-2">
                        <c:forEach var="t" items="${overdue}">
                            <div class="p-3 rounded-3 bg-danger-subtle border border-danger-subtle">
                                <div class="fw-semibold"><c:out value="${t.title}"/></div>
                                <div class="small text-secondary">Due <c:out value="${t.dueDate}"/></div>
                            </div>
                        </c:forEach>
                        <c:if test="${empty overdue}">
                            <div class="text-secondary">No overdue tasks. Nice work.</div>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="<c:url value='/webjars/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>


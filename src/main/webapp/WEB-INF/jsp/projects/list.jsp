<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<!doctype html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Projects"/>
    <%@ include file="/WEB-INF/jsp/partials/head.jspf" %>
</head>
<body class="bg-surface">
<%@ include file="/WEB-INF/jsp/partials/nav.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-4">
        <div>
            <h1 class="h3 mb-1">Projects</h1>
            <p class="text-secondary mb-0">Create projects (Admin) and manage tasks.</p>
        </div>
    </div>

    <div class="row g-3">
        <div class="col-lg-7">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <div class="table-responsive">
                        <table class="table align-middle mb-0">
                            <thead>
                            <tr class="text-secondary">
                                <th>Name</th>
                                <th>Status</th>
                                <th>Updated</th>
                                <th></th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="p" items="${projects}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${p.name}"/></td>
                                    <td><span class="badge text-bg-light border"><c:out value="${p.status}"/></span></td>
                                    <td class="text-secondary small"><c:out value="${p.updatedAt}"/></td>
                                    <td class="text-end">
                                        <a class="btn btn-sm btn-outline-primary" href="<c:url value='/projects/${p.id}'/>">Open</a>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty projects}">
                                <tr>
                                    <td colspan="4" class="text-secondary">No projects yet.</td>
                                </tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <c:if test="${currentUserRole == 'ROLE_ADMIN'}">
            <div class="col-lg-5">
                <div class="card shadow-sm border-0">
                    <div class="card-body">
                        <h2 class="h5 mb-3">Create Project</h2>
                        <form:form method="post" action="${pageContext.request.contextPath}/projects" modelAttribute="form" cssClass="vstack gap-3">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <div>
                                <label class="form-label">Project name</label>
                                <form:input path="name" cssClass="form-control" placeholder="e.g., Website Revamp"/>
                                <form:errors path="name" cssClass="text-danger small"/>
                            </div>
                            <div>
                                <label class="form-label">Description</label>
                                <form:textarea path="description" cssClass="form-control" rows="3" placeholder="Optional"/>
                            </div>
                            <div>
                                <label class="form-label">Add members</label>
                                <form:select path="memberIds" multiple="true" cssClass="form-select" size="8">
                                    <c:forEach var="u" items="${allUsers}">
                                        <option value="${u.id}"><c:out value="${u.name}"/> (<c:out value="${u.email}"/>)</option>
                                    </c:forEach>
                                </form:select>
                                <div class="text-secondary small mt-1">Optional. Only registered users appear here.</div>
                            </div>
                            <button class="btn btn-primary" type="submit">Create</button>
                            <div class="text-secondary small">Members can only view assigned projects.</div>
                        </form:form>
                    </div>
                </div>
            </div>
        </c:if>
    </div>
</div>

<script src="<c:url value='/webjars/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>

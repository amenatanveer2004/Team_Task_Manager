<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="en">
<head>
    <c:set var="pageTitle" value="Project"/>
    <%@ include file="/WEB-INF/jsp/partials/head.jspf" %>
</head>
<body class="bg-surface">
<%@ include file="/WEB-INF/jsp/partials/nav.jspf" %>

<div class="container py-4">
    <div class="d-flex flex-wrap align-items-end justify-content-between gap-3 mb-4">
        <div>
            <h1 class="h3 mb-1"><c:out value="${project.name}"/></h1>
            <p class="text-secondary mb-0"><c:out value="${project.description}"/></p>
            <div class="mt-2">
                <span class="badge text-bg-light border">Status: <c:out value="${project.status}"/></span>
            </div>
        </div>
        <a class="btn btn-outline-secondary" href="<c:url value='/projects'/>">Back</a>
    </div>

    <div class="row g-3">
        <div class="col-lg-8">
            <div class="card shadow-sm border-0">
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-center mb-2">
                        <h2 class="h5 mb-0">Tasks</h2>
                    </div>
                    <div class="table-responsive">
                        <table class="table align-middle">
                            <thead>
                            <tr class="text-secondary">
                                <th>Title</th>
                                <th>Assignee</th>
                                <th>Status</th>
                                <th>Due</th>
                                <th></th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach var="t" items="${tasks}">
                                <tr>
                                    <td class="fw-semibold"><c:out value="${t.title}"/></td>
                                    <td class="text-secondary small">
                                        <c:choose>
                                            <c:when test="${t.assignee != null}"><c:out value="${t.assignee.name}"/></c:when>
                                            <c:otherwise>Unassigned</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td><span class="badge text-bg-light border"><c:out value="${t.status}"/></span></td>
                                    <td><c:out value="${t.dueDate}"/></td>
                                    <td class="text-end">
                                        <c:choose>
                                            <c:when test="${currentUserRole == 'ROLE_ADMIN' || (t.assignee != null && t.assignee.id == currentUserId)}">
                                                <form method="post" action="<c:url value='/tasks/${t.id}/status'/>" class="d-inline">
                                                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                                    <input type="hidden" name="projectId" value="${project.id}"/>
                                                    <select class="form-select form-select-sm d-inline-block w-auto" name="status" onchange="this.form.submit()">
                                                        <option value="TODO" ${t.status.name() == 'TODO' ? 'selected' : ''}>TODO</option>
                                                        <option value="IN_PROGRESS" ${t.status.name() == 'IN_PROGRESS' ? 'selected' : ''}>IN_PROGRESS</option>
                                                        <option value="DONE" ${t.status.name() == 'DONE' ? 'selected' : ''}>DONE</option>
                                                    </select>
                                                </form>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="text-secondary small">No access</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            <c:if test="${empty tasks}">
                                <tr>
                                    <td colspan="5" class="text-secondary">No tasks yet.</td>
                                </tr>
                            </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>

        <div class="col-lg-4">
            <c:if test="${currentUserRole == 'ROLE_ADMIN'}">
                <div class="card shadow-sm border-0 mb-3">
                    <div class="card-body">
                        <h2 class="h5 mb-3">Create Task</h2>
                        <form method="post" action="<c:url value='/tasks'/>" class="vstack gap-2">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <input type="hidden" name="projectId" value="${project.id}"/>
                            <div>
                                <label class="form-label">Title</label>
                                <input class="form-control" name="title" required/>
                            </div>
                            <div>
                                <label class="form-label">Description</label>
                                <textarea class="form-control" name="description" rows="3"></textarea>
                            </div>
                            <div>
                                <label class="form-label">Due date</label>
                                <input class="form-control" type="date" name="dueDate" required/>
                            </div>
                            <div>
                                <label class="form-label">Assignee</label>
                                <select class="form-select" name="assigneeId">
                                    <option value="">Unassigned</option>
                                    <c:forEach var="a" items="${assignees}">
                                        <option value="${a.id}"><c:out value="${a.name}"/> (<c:out value="${a.email}"/>)</option>
                                    </c:forEach>
                                </select>
                            </div>
                            <button class="btn btn-primary" type="submit">Add Task</button>
                        </form>
                    </div>
                </div>
            </c:if>

            <c:if test="${isProjectAdmin}">
                <div class="card shadow-sm border-0 mb-3">
                    <div class="card-body">
                        <h2 class="h5 mb-3">Project Settings</h2>
                        <form method="post" action="<c:url value='/projects/${project.id}'/>" class="vstack gap-2">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <div>
                                <label class="form-label">Name</label>
                                <input class="form-control" name="name" value="${updateProjectForm.name}" required/>
                            </div>
                            <div>
                                <label class="form-label">Description</label>
                                <textarea class="form-control" name="description" rows="3"><c:out value="${updateProjectForm.description}"/></textarea>
                            </div>
                            <div>
                                <label class="form-label">Status</label>
                                <select class="form-select" name="status">
                                    <c:forEach var="s" items="${projectStatuses}">
                                        <option value="${s}" ${s == project.status ? 'selected' : ''}><c:out value="${s}"/></option>
                                    </c:forEach>
                                </select>
                            </div>
                            <button class="btn btn-outline-primary" type="submit">Save</button>
                        </form>
                    </div>
                </div>
            </c:if>

            <c:if test="${isProjectAdmin}">
                <div class="card shadow-sm border-0">
                    <div class="card-body">
                        <h2 class="h5 mb-3">Add Team Member</h2>
                        <form method="post" action="<c:url value='/projects/${project.id}/members'/>" class="vstack gap-2">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <div>
                                <label class="form-label">Member email</label>
                                <input class="form-control" type="email" name="email" placeholder="member@company.com" required/>
                            </div>
                            <button class="btn btn-outline-primary" type="submit">Add</button>
                        </form>
                        <div class="text-secondary small mt-2">Member must have signed up first.</div>
                    </div>
                </div>
            </c:if>
        </div>
    </div>
</div>

<script src="<c:url value='/webjars/bootstrap/js/bootstrap.bundle.min.js'/>"></script>
</body>
</html>

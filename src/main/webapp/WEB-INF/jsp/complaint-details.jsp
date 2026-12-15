<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en"><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width,initial-scale=1"><title>Complaint Details</title><link rel="stylesheet" href="${pageContext.request.contextPath}/css/portal.css"></head>
<body><main class="container panel" style="max-width:850px;margin:32px auto;padding:24px">
    <h1>Complaint #<c:out value="${complaint.complaintId}"/></h1>
    <dl>
        <dt>Title</dt><dd><c:out value="${complaint.title}"/></dd>
        <dt>Issue type</dt><dd><c:out value="${complaint.issueType}"/></dd>
        <dt>Description</dt><dd><c:out value="${complaint.description}"/></dd>
        <dt>Water source</dt><dd><c:out value="${complaint.waterSource}"/></dd>
        <dt>Location</dt><dd><c:out value="${complaint.locationArea}"/> — <c:out value="${complaint.fullAddress}"/></dd>
        <dt>Postal code</dt><dd><c:out value="${complaint.pincode}"/></dd>
        <dt>Issue date</dt><dd><c:out value="${complaint.issueDate}"/></dd>
        <dt>Severity</dt><dd><c:out value="${complaint.severity}"/></dd>
        <dt>Status</dt><dd><c:out value="${complaint.status}"/></dd>
        <c:if test="${not empty complaint.imagePath}">
            <dt>Photo</dt><dd><c:url var="photoUrl" value="/complaint-image"><c:param name="id" value="${complaint.complaintId}"/></c:url><img src="${photoUrl}" alt="Complaint photo" style="max-width:420px;width:100%"></dd>
        </c:if>
        <dt>Admin remarks</dt><dd><c:out value="${complaint.adminRemarks}" default="—"/></dd>
        <dt>Reported by</dt><dd><c:out value="${complaint.userName}"/> (<c:out value="${complaint.userEmail}"/>)</dd>
    </dl>
    <a href="${pageContext.request.contextPath}/${sessionScope.role == 'admin' ? 'manage-complaints' : 'my-complaints'}">Back to complaints</a>
</main><%@ include file="fragments/footer.jsp" %>
</body></html>

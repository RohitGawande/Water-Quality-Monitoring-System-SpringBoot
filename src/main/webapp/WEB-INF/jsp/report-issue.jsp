<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    HttpSession userSession = request.getSession(false);
    if(userSession == null || userSession.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/user-login");
        return;
    }
    String userName = (String) userSession.getAttribute("userName");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Report Water Issue - Water Quality Monitoring System</title>
    
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/portal.css">
</head>
<body class="work-page">
    <%@ include file="fragments/user-navbar.jsp" %>
    
    <div class="report-form-container">
        <h2 class="form-title">Report Water Quality Issue</h2>
        
        <% if(request.getAttribute("success") != null) { %>
            <div class="alert alert-success">
                <%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(request.getAttribute("success"), "")) %>
            </div>
        <% } %>
        
        <% if(request.getAttribute("error") != null) { %>
            <div class="alert alert-error">
                <%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(request.getAttribute("error"), "")) %>
            </div>
        <% } %>
        
        <form action="${pageContext.request.contextPath}/report-issue" method="post" enctype="multipart/form-data"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="form-group">
                <label for="title">Complaint Title *</label>
                <input type="text" id="title" name="title" maxlength="200" required placeholder="e.g., Muddy water in morning supply">
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="issueType">Issue Type *</label>
                    <select id="issueType" name="issueType" required>
                        <option value="">Select Issue Type</option>
                        <option value="Dirty Water">Dirty Water</option>
                        <option value="Sewage Mixed Water">Sewage Mixed Water</option>
                        <option value="Bad Smell">Bad Smell</option>
                        <option value="Muddy Water">Muddy Water</option>
                        <option value="Low Supply">Low Supply</option>
                        <option value="Leakage">Leakage</option>
                        <option value="Tanker Quality Issue">Tanker Quality Issue</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label for="waterSource">Water Source *</label>
                    <select id="waterSource" name="waterSource" required>
                        <option value="">Select Water Source</option>
                        <option value="Tap Water">Tap Water</option>
                        <option value="Borewell">Borewell</option>
                        <option value="Tanker">Tanker</option>
                        <option value="Hand Pump">Hand Pump</option>
                        <option value="River/Pond">River/Pond</option>
                        <option value="Other">Other</option>
                    </select>
                </div>
            </div>
            
            <div class="form-group">
                <label for="description">Description *</label>
                <textarea id="description" name="description" maxlength="4000" rows="4" required placeholder="Please provide detailed description of the issue..."></textarea>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="locationArea">Area/Location *</label>
                    <input type="text" id="locationArea" name="locationArea" maxlength="150" required placeholder="e.g., Andheri East">
                </div>
                
                <div class="form-group">
                    <label for="pincode">Pincode *</label>
                    <input type="text" id="pincode" name="pincode" pattern="[0-9]{6}" required placeholder="6-digit pincode">
                </div>
            </div>
            
            <div class="form-group">
                <label for="fullAddress">Full Address *</label>
                <textarea id="fullAddress" name="fullAddress" maxlength="2000" rows="2" required placeholder="Complete address with landmark"></textarea>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="issueDate">Date of Issue *</label>
                    <input type="date" id="issueDate" name="issueDate" required>
                </div>
                
                <div class="form-group">
                    <label for="severity">Severity Level</label>
                    <select id="severity" name="severity">
                        <option value="Low">Low</option>
                        <option value="Medium" selected>Medium</option>
                        <option value="High">High</option>
                        <option value="Critical">Critical</option>
                    </select>
                </div>
            </div>
            
            <div class="form-group">
                <label for="image">Upload Image (Optional)</label>
                <input type="file" id="image" name="image" accept="image/jpeg,image/png,image/jpg">
                <small style="color: #666; display: block; margin-top: 0.25rem;">Upload photo evidence (Max 5MB, JPG/PNG only)</small>
            </div>
            
            <button type="submit" class="btn-submit">Submit Complaint</button>
        </form>
    </div>
    
    <script>
        // Set default date to today
        const today = new Date();
        const date = [today.getFullYear(), String(today.getMonth() + 1).padStart(2, '0'), String(today.getDate()).padStart(2, '0')].join('-');
        const issueDate = document.getElementById('issueDate');
        issueDate.max = date;
        issueDate.value = date;
    </script>
<%@ include file="fragments/footer.jsp" %>
</body>
</html>

<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="com.wqms.model.User" %>
<%
    HttpSession userSession = request.getSession(false);
    if(userSession == null || userSession.getAttribute("userId") == null) {
        response.sendRedirect(request.getContextPath() + "/user-login");
        return;
    }
    
    Integer userId = (Integer) userSession.getAttribute("userId");
    String userName = (String) userSession.getAttribute("userName");
    
    User user = (User) request.getAttribute("user");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Profile - Water Quality Monitoring System</title>
    
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/portal.css">
</head>
<body class="work-page">
    <%@ include file="fragments/user-navbar.jsp" %>
    
    <div class="profile-container">
        <div class="profile-header">
            
            <h2><%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(userName, "")) %></h2>
            <p><%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getEmail(), "")) %></p>
        </div>
        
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
        
        <div class="nav-tabs">
            <button class="tab-btn active" onclick="showTab('profile')">Edit Profile</button>
            <button class="tab-btn" onclick="showTab('password')">Change Password</button>
        </div>
        
        <!-- Edit Profile Tab -->
        <div id="profile-tab" class="tab-content active">
            <form action="${pageContext.request.contextPath}/user-profile" method="post" class="profile-form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" maxlength="150" value="<%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getFullName(), "")) %>" required>
                </div>
                
                <div class="form-group">
                    <label for="email">Email (Cannot be changed)</label>
                    <input type="email" id="email" value="<%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getEmail(), "")) %>" disabled style="background: #f5f5f5;">
                </div>
                
                <div class="form-group">
                    <label for="mobile">Mobile Number</label>
                    <input type="tel" id="mobile" name="mobile" maxlength="10" value="<%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getMobile(), "")) %>" pattern="[0-9]{10}" required>
                </div>
                
                <div class="form-group">
                    <label for="address">Address</label>
                    <textarea id="address" name="address" maxlength="2000" rows="2"><%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getAddress() != null ? user.getAddress() : "", "")) %></textarea>
                </div>
                
                <div class="form-row">
                    <div class="form-group">
                        <label for="city">City</label>
                        <input type="text" id="city" name="city" maxlength="100" value="<%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getCity() != null ? user.getCity() : "", "")) %>">
                    </div>
                    <div class="form-group">
                        <label for="location">Area/Location</label>
                        <input type="text" id="location" name="location" maxlength="150" value="<%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getLocation() != null ? user.getLocation() : "", "")) %>">
                    </div>
                </div>
                
                <div class="form-group">
                    <label for="pincode">Pincode</label>
                    <input type="text" id="pincode" name="pincode" maxlength="6" value="<%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(user.getPincode() != null ? user.getPincode() : "", "")) %>" pattern="[0-9]{6}">
                </div>
                
                <button type="submit" class="btn-save">Update Profile</button>
            </form>
        </div>
        
        <!-- Change Password Tab -->
        <div id="password-tab" class="tab-content">
            <form action="${pageContext.request.contextPath}/change-password" method="post" class="profile-form"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
                <div class="form-group">
                    <label for="currentPassword">Current Password</label>
                    <input type="password" id="currentPassword" name="currentPassword" maxlength="72" required>
                </div>
                
                <div class="form-group">
                    <label for="newPassword">New Password</label>
                    <input type="password" id="newPassword" name="newPassword" required minlength="8" maxlength="72">
                </div>
                
                <div class="form-group">
                    <label for="confirmPassword">Confirm New Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required minlength="8" maxlength="72">
                </div>
                
                <button type="submit" class="btn-save">Change Password</button>
            </form>
        </div>
    </div>
    
    <script>
        function showTab(tabName) {
            // Hide all tabs
            document.getElementById('profile-tab').classList.remove('active');
            document.getElementById('password-tab').classList.remove('active');
            
            // Remove active class from all buttons
            document.querySelectorAll('.tab-btn').forEach(btn => {
                btn.classList.remove('active');
            });
            
            // Show selected tab
            if(tabName === 'profile') {
                document.getElementById('profile-tab').classList.add('active');
                document.querySelectorAll('.tab-btn')[0].classList.add('active');
            } else {
                document.getElementById('password-tab').classList.add('active');
                document.querySelectorAll('.tab-btn')[1].classList.add('active');
            }
        }
    </script>
<%@ include file="fragments/footer.jsp" %>
</body>
</html>

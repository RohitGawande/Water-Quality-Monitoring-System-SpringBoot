<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>User Registration - Water Quality Monitoring System</title>
    
<link rel="stylesheet" href="${pageContext.request.contextPath}/css/portal.css">
</head>
<body class="auth-page"><header class="site-header"><nav class="portal-nav"><a class="brand" href="${pageContext.request.contextPath}/"><span class="brand-mark">W</span><span>Water Quality Portal<small>Citizen services</small></span></a><div class="portal-links"><a href="${pageContext.request.contextPath}/user-login">Citizen login</a><a href="${pageContext.request.contextPath}/admin-login">Admin login</a><a class="btn small" href="${pageContext.request.contextPath}/user-register">Register</a></div></nav></header>
    <div class="register-container">
        <div class="register-header">
            <h2>Create Account</h2>
            <p>Join us in ensuring clean water for everyone</p>
        </div>
        
        <% if(request.getAttribute("error") != null) { %>
            <div class="alert alert-error">
                <%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(request.getAttribute("error"), "")) %>
            </div>
        <% } %>
        
        <% if(request.getAttribute("success") != null) { %>
            <div class="alert alert-success">
                <%= org.springframework.web.util.HtmlUtils.htmlEscape(java.util.Objects.toString(request.getAttribute("success"), "")) %>
            </div>
        <% } %>
        
        <form action="${pageContext.request.contextPath}/user-register" method="post"><input type="hidden" name="_csrf" value="${sessionScope.csrfToken}">
            <div class="form-row">
                <div class="form-group">
                    <label for="fullName">Full Name *</label>
                    <input type="text" id="fullName" name="fullName" maxlength="150" required>
                </div>
                <div class="form-group">
                    <label for="email">Email *</label>
                    <input type="email" id="email" name="email" maxlength="190" required>
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="mobile">Mobile Number *</label>
                    <input type="tel" id="mobile" name="mobile" maxlength="10" pattern="[0-9]{10}" required>
                </div>
                <div class="form-group">
                    <label for="city">City *</label>
                    <input type="text" id="city" name="city" maxlength="100" required>
                </div>
            </div>
            
            <div class="form-group">
                <label for="address">Address *</label>
                <textarea id="address" name="address" maxlength="2000" rows="2" required></textarea>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="location">Area/Location *</label>
                    <input type="text" id="location" name="location" maxlength="150" required>
                </div>
                <div class="form-group">
                    <label for="pincode">Pincode *</label>
                    <input type="text" id="pincode" name="pincode" maxlength="6" pattern="[0-9]{6}" required>
                </div>
            </div>
            
            <div class="form-row">
                <div class="form-group">
                    <label for="password">Password *</label>
                    <input type="password" id="password" name="password" required minlength="8" maxlength="72">
                </div>
                <div class="form-group">
                    <label for="confirmPassword">Confirm Password *</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required minlength="8" maxlength="72">
                </div>
            </div>
            
            <button type="submit" class="btn-register">Register</button>
        </form>
        
        <div class="auth-footer">
            <p>Already have an account? <a href="${pageContext.request.contextPath}/user-login">Login here</a></p>
            <p><a href="${pageContext.request.contextPath}/">← Back to Home</a></p>
        </div>
    </div>
<%@ include file="fragments/footer.jsp" %></body>
</html>

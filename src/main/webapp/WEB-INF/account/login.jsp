<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:view title="Đăng nhập">
    <div class="auth-card">
        <img src="<c:url value='/assets/pictures/hero.jpg' />" alt="Cây bonsai">
        <div class="auth-body">
            <h1>Đăng nhập</h1>
            <c:if test="${not empty error}">
                <div class="alert alert-danger"><c:out value="${error}" /></div>
            </c:if>
            <form action="<c:url value='/account/login' />" method="post">
                <label class="form-label" for="username">Tên đăng nhập</label>
                <input class="form-control mb-3" id="username" name="username" value="<c:out value='${param.username}' />" required autofocus>
                <label class="form-label" for="password">Mật khẩu</label>
                <input class="form-control mb-4" type="password" id="password" name="password" required>
                <button type="submit" class="btn btn-brand w-100">Đăng nhập</button>
            </form>
            <p class="mt-3 mb-0">Chưa có tài khoản? <a href="<c:url value='/account/register' />">Đăng ký</a></p>
        </div>
    </div>
</t:view>

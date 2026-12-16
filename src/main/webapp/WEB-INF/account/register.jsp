<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:view title="Đăng ký">
    <div class="auth-card">
        <img src="<c:url value='/assets/pictures/2.jpg' />" alt="Cây bonsai">
        <div class="auth-body">
            <h1>Tạo tài khoản</h1>
            <%-- Câu lỗi khi đăng ký sai: tên, mật khẩu ngắn, nhập lại không khớp, trùng tên. --%>
            <c:if test="${not empty error}">
                <div class="alert alert-danger"><c:out value="${error}" /></div>
            </c:if>
            <form action="<c:url value='/account/register' />" method="post" novalidate>
                <label class="form-label" for="username">Tên đăng nhập</label>
                <input class="form-control mb-3" id="username" name="username" value="<c:out value='${param.username}' />" autofocus>
                <label class="form-label" for="password">Mật khẩu (ít nhất 6 ký tự)</label>
                <input class="form-control mb-3" type="password" id="password" name="password">
                <label class="form-label" for="confirm">Nhập lại mật khẩu</label>
                <input class="form-control mb-4" type="password" id="confirm" name="confirm">
                <button type="submit" class="btn btn-brand w-100">Đăng ký</button>
            </form>
            <p class="mt-3 mb-0">Đã có tài khoản? <a href="<c:url value='/account/login' />">Đăng nhập</a></p>
        </div>
    </div>
</t:view>

<%@ page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:view title="Không tìm thấy">
    <div class="empty">
        <h1>404</h1>
        <p>Không tìm thấy trang hoặc sản phẩm này.</p>
        <a class="btn btn-brand" href="<c:url value='/' />">Về trang chủ</a>
    </div>
</t:view>

<%@ page contentType="text/html" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:view title="Có lỗi">
    <%-- Không in chi tiết lỗi ra trang; xem log Tomcat --%>
    <div class="empty">
        <h1>Có lỗi xảy ra</h1>
        <p>Có thể chưa kết nối được MongoDB Atlas. Kiểm tra mạng, Network Access và biến <code>MONGODB_URI</code>.</p>
        <a class="btn btn-brand" href="<c:url value='/' />">Về trang chủ</a>
    </div>
</t:view>

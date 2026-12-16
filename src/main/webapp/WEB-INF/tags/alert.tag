<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Thông báo flash: controller lưu vào session trước khi redirect, hiện ở trang sau MỘT lần rồi xóa bên dưới. --%>
<c:if test="${not empty sessionScope.flashMessage}">
    <div class="alert alert-${sessionScope.flashType} shadow-sm" role="alert">
        <c:out value="${sessionScope.flashMessage}" />
    </div>
    <%-- Hiện một lần rồi xóa --%>
    <c:remove var="flashType" scope="session" />
    <c:remove var="flashMessage" scope="session" />
</c:if>

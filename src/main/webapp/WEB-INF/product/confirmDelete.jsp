<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<t:view title="Xác nhận xóa">
    <div class="auth-card">
        <c:if test="${not empty product.image}">
            <img src="<c:url value='/assets/pictures/' />${fn:escapeXml(product.image)}" alt="">
        </c:if>
        <div class="auth-body">
            <h1>Xóa sản phẩm?</h1>
            <p><strong><c:out value="${product.name}" /></strong><br>
               <c:out value="${product.category}" /> · <fmt:formatNumber value="${product.price}" pattern="#,##0" /> ₫</p>
            <%-- Hai nút cùng tên action: "Có, xóa" gửi yes, "Không" gửi no. Xóa chỉ chạy bằng POST. --%>
            <form action="<c:url value='/product/delete' />" method="post" class="d-flex gap-2">
                <input type="hidden" name="id" value="<c:out value='${product.id}' />">
                <button type="submit" name="action" value="yes" class="btn btn-danger flex-fill">Có, xóa</button>
                <button type="submit" name="action" value="no" class="btn btn-outline-secondary flex-fill">Không</button>
            </form>
        </div>
    </div>
</t:view>

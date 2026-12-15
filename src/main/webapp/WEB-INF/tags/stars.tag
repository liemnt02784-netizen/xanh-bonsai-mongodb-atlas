<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="value" required="true" type="java.lang.Double" %>
<%@ attribute name="count" required="false" type="java.lang.Integer" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%-- Năm ngôi sao: đầy, nửa hoặc rỗng theo điểm trung bình --%>
<span class="stars" title="${value} trên 5 sao">
    <c:forEach var="i" begin="1" end="5">
        <i class="bi ${value >= i ? 'bi-star-fill' : (value >= i - 0.5 ? 'bi-star-half' : 'bi-star')}"></i>
    </c:forEach>
    <c:if test="${count != null}">
        <small><c:choose><c:when test="${count == 0}">Chưa có đánh giá</c:when><c:otherwise><fmt:formatNumber value="${value}" pattern="0.0" /> (${count})</c:otherwise></c:choose></small>
    </c:if>
</span>

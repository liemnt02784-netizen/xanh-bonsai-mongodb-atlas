<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<t:view title="${product.name}">
    <a class="back-link" href="<c:url value='/product/index' />"><i class="bi bi-arrow-left"></i> Bộ sưu tập</a>
    <article class="detail">
        <c:choose>
            <c:when test="${not empty product.image}">
                <img class="detail-photo" src="<c:url value='/assets/pictures/' />${fn:escapeXml(product.image)}" alt="<c:out value='${product.name}' />">
            </c:when>
            <c:otherwise><div class="detail-photo no-photo"><i class="bi bi-image"></i></div></c:otherwise>
        </c:choose>
        <div>
            <span class="tag"><c:out value="${product.category}" /></span>
            <h1><c:out value="${product.name}" /></h1>
            <p class="detail-price"><fmt:formatNumber value="${product.price}" pattern="#,##0" /> ₫</p>
            <%-- Mỗi cây có thông tin khác nhau: đọc thẳng từ document con details --%>
            <c:if test="${not empty product.details}">
                <dl class="detail-list">
                    <c:forEach var="d" items="${product.details}">
                        <div><dt><c:out value="${d.key}" /></dt><dd><c:out value="${d.value}" /></dd></div>
                    </c:forEach>
                </dl>
            </c:if>
            <div class="d-flex gap-2 mt-4">
                <a class="btn btn-brand" href="<c:url value='/product/edit'><c:param name='id' value='${product.id}' /></c:url>"><i class="bi bi-pencil"></i> Sửa</a>
                <a class="btn btn-outline-danger" href="<c:url value='/product/confirmDelete'><c:param name='id' value='${product.id}' /></c:url>"><i class="bi bi-trash3"></i> Xóa</a>
            </div>
        </div>
    </article>

    <c:if test="${not empty related}">
        <h2 class="section-title">Cây cùng danh mục</h2>
        <div class="row g-4">
            <c:forEach var="p" items="${related}">
                <div class="col-6 col-lg-3">
                    <a class="category-card" href="<c:url value='/product/detail'><c:param name='id' value='${p.id}' /></c:url>">
                        <c:choose>
                            <c:when test="${not empty p.image}">
                                <img src="<c:url value='/assets/pictures/' />${fn:escapeXml(p.image)}" alt="">
                            </c:when>
                            <c:otherwise><div class="no-photo related-empty"><i class="bi bi-image"></i></div></c:otherwise>
                        </c:choose>
                        <span><c:out value="${p.name}" /></span>
                    </a>
                </div>
            </c:forEach>
        </div>
    </c:if>
</t:view>

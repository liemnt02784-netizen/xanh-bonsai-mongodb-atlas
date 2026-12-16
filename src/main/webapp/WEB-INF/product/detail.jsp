<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Trang chi tiết một cây. product, related, reviewed do ProductController.detail gắn vào request. --%>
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
            <t:stars value="${product.averageRating}" count="${product.ratingCount}" />
            <p class="detail-price"><fmt:formatNumber value="${product.price}" pattern="#,##0" /> ₫</p>
            <%-- Mỗi cây có thông tin khác nhau: đọc thẳng từ document con details --%>
            <%-- details là document con: cây nào có trường nào thì in trường đó, không cố định cột như SQL. --%>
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

    <%-- Đánh giá nằm ngay trong document sản phẩm (mảng reviews), không có bảng riêng --%>
    <section class="reviews" id="danh-gia">
        <h2 class="section-title">Đánh giá của khách <small>${product.ratingCount} lượt</small></h2>
        <div class="review-grid">
            <div class="form-card">
                <c:choose>
                    <c:when test="${reviewed}">
                        <p class="m-0"><i class="bi bi-check-circle text-success"></i> Bạn đã đánh giá cây này. Cảm ơn bạn!</p>
                    </c:when>
                    <c:otherwise>
                        <%-- Form chấm sao, gửi POST /product/review. Chỉ hiện khi người này chưa chấm cây này. --%>
                        <form action="<c:url value='/product/review' />" method="post" novalidate>
                            <input type="hidden" name="id" value="${product.id}">
                            <label class="form-label fw-semibold d-block">Bạn chấm mấy sao?</label>
                            <%-- Xếp ngược 5 đến 1 để CSS tô sáng các sao bên trái sao đang chọn --%>
                            <div class="star-input">
                                <c:forEach var="i" begin="0" end="4">
                                    <c:set var="n" value="${5 - i}" />
                                    <input type="radio" id="sao${n}" name="rating" value="${n}" ${ratingText == n.toString() ? 'checked' : ''}>
                                    <label for="sao${n}" title="${n} sao"><i class="bi bi-star-fill"></i></label>
                                </c:forEach>
                            </div>
                            <textarea class="form-control mt-3" name="comment" rows="3" maxlength="300" placeholder="Cảm nhận của bạn (không bắt buộc)"><c:out value="${commentText}" /></textarea>
                            <c:if test="${not empty reviewError}"><div class="text-danger small mt-2"><c:out value="${reviewError}" /></div></c:if>
                            <button type="submit" class="btn btn-brand mt-3"><i class="bi bi-send"></i> Gửi đánh giá</button>
                        </form>
                    </c:otherwise>
                </c:choose>
            </div>
            <div>
                <c:if test="${empty product.reviews}"><p class="text-secondary">Chưa có đánh giá nào. Hãy là người đầu tiên!</p></c:if>
                <%-- In mảng reviews nằm ngay trong document cây (không cần JOIN bảng khác). --%>
                <c:forEach var="r" items="${product.reviews}">
                    <div class="review">
                        <div class="d-flex justify-content-between flex-wrap gap-2">
                            <strong><i class="bi bi-person-circle"></i> <c:out value="${r.username}" /></strong>
                            <span class="text-secondary small"><fmt:formatDate value="${r.createdDate}" pattern="dd/MM/yyyy" timeZone="Asia/Ho_Chi_Minh" /></span>
                        </div>
                        <t:stars value="${r.rating}" />
                        <c:if test="${not empty r.comment}"><p class="mb-0 mt-1"><c:out value="${r.comment}" /></p></c:if>
                    </div>
                </c:forEach>
            </div>
        </div>
    </section>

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

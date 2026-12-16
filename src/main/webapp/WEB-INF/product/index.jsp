<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%-- Trang danh sách. Dữ liệu do ProductController.index gắn vào request: products, page, pageCount, total, smart... --%>
<t:view title="Sản phẩm">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-3 gap-2">
        <h1 class="section-title m-0">Bộ sưu tập <small>${total} sản phẩm</small></h1>
        <a class="btn btn-brand" href="<c:url value='/product/create' />"><i class="bi bi-plus-lg"></i> Thêm sản phẩm</a>
    </div>

    <%-- Form tìm kiếm dùng GET: chữ tìm nằm trên đường dẫn (?q=...), chép link gửi người khác được. --%>
    <form class="filter-bar row g-2" action="<c:url value='/product/index' />" method="get">
        <div class="col-md-5">
            <input class="form-control" name="q" value="<c:out value='${q}' />" placeholder="Tìm theo tên, gõ không dấu cũng được...">
        </div>
        <div class="col-md-3">
            <select class="form-select" name="category">
                <option value="">Tất cả danh mục</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat}" ${cat == category ? 'selected' : ''}>${cat}</option>
                </c:forEach>
            </select>
        </div>
        <div class="col-md-3">
            <select class="form-select" name="sort">
                <option value="">Sắp xếp theo tên</option>
                <option value="price_asc" ${sort == 'price_asc' ? 'selected' : ''}>Giá tăng dần</option>
                <option value="price_desc" ${sort == 'price_desc' ? 'selected' : ''}>Giá giảm dần</option>
            </select>
        </div>
        <div class="col-md-1"><button type="submit" class="btn btn-brand w-100" title="Tìm"><i class="bi bi-search"></i></button></div>
    </form>

    <%-- smart = true khi kết quả lấy từ Atlas Search. --%>
    <c:if test="${smart}">
        <p class="smart-note"><i class="bi bi-stars"></i> Kết quả từ <b>Atlas Search</b>: tìm cả khi gõ không dấu hoặc sai một chữ.</p>
    </c:if>
    <c:choose>
        <c:when test="${emptyShop}">
            <div class="empty">
                <p>Cửa hàng chưa có sản phẩm nào.</p>
                <%-- Nút nạp 30 cây mẫu, chỉ hiện khi cửa hàng trống. --%>
                <form action="<c:url value='/product/seed' />" method="post">
                    <button type="submit" class="btn btn-outline-brand"><i class="bi bi-magic"></i> Nạp dữ liệu mẫu</button>
                </form>
            </div>
        </c:when>
        <c:when test="${empty products}">
            <div class="empty">Không tìm thấy sản phẩm phù hợp.</div>
        </c:when>
    </c:choose>

    <div class="row g-4">
        <%-- Lặp qua danh sách Product, mỗi cây in một thẻ. ${p.name} gọi p.getName(). --%>
        <c:forEach var="p" items="${products}">
            <div class="col-sm-6 col-lg-3">
                <div class="plant-card">
                    <a class="plant-link" href="<c:url value='/product/detail'><c:param name='id' value='${p.id}' /></c:url>">
                    <c:choose>
                        <c:when test="${not empty p.image}">
                            <img class="plant-photo" src="<c:url value='/assets/pictures/' />${fn:escapeXml(p.image)}" alt="<c:out value='${p.name}' />">
                        </c:when>
                        <c:otherwise><div class="plant-photo no-photo"><i class="bi bi-image"></i></div></c:otherwise>
                    </c:choose>
                    </a>
                    <div class="plant-body">
                        <span class="tag"><c:out value="${p.category}" /></span>
                        <h2><a href="<c:url value='/product/detail'><c:param name='id' value='${p.id}' /></c:url>"><c:out value="${p.name}" /></a></h2>
                        <t:stars value="${p.averageRating}" count="${p.ratingCount}" />
                        <div class="price"><fmt:formatNumber value="${p.price}" pattern="#,##0" /> ₫</div>
                        <div class="d-flex gap-2">
                            <a class="btn btn-sm btn-outline-brand flex-fill" href="<c:url value='/product/edit'><c:param name='id' value='${p.id}' /></c:url>"><i class="bi bi-pencil"></i> Sửa</a>
                            <a class="btn btn-sm btn-outline-danger flex-fill" href="<c:url value='/product/confirmDelete'><c:param name='id' value='${p.id}' /></c:url>"><i class="bi bi-trash3"></i> Xóa</a>
                        </div>
                    </div>
                </div>
            </div>
        </c:forEach>
    </div>

    <%-- Thanh phân trang, chỉ hiện khi có hơn 1 trang. --%>
    <c:if test="${pageCount > 1}">
        <nav class="mt-4">
            <ul class="pagination justify-content-center">
                <c:forEach var="i" begin="1" end="${pageCount}">
                    <c:url var="pageLink" value="/product/index">
                        <c:param name="q" value="${q}" />
                        <c:param name="category" value="${category}" />
                        <c:param name="sort" value="${sort}" />
                        <c:param name="page" value="${i}" />
                    </c:url>
                    <li class="page-item ${i == page ? 'active' : ''}"><a class="page-link" href="${fn:escapeXml(pageLink)}">${i}</a></li>
                </c:forEach>
            </ul>
        </nav>
    </c:if>
</t:view>

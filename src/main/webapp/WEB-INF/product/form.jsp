<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- Form dùng chung cho THÊM và SỬA. editing do ProductController.showForm gắn vào request. --%>
<t:view title="${editing ? 'Sửa sản phẩm' : 'Thêm sản phẩm'}">
    <h1 class="section-title">${editing ? 'Sửa sản phẩm' : 'Thêm sản phẩm'}</h1>
    <%-- Sửa thì gửi tới /product/update, thêm thì /product/create. novalidate: tắt kiểm tra của trình duyệt, server tự validate. --%>
    <form class="form-card" action="<c:url value="${editing ? '/product/update' : '/product/create'}" />" method="post" novalidate>
        <%-- Ô ẩn id: chỉ có khi sửa, để server biết sửa cây nào. --%>
        <c:if test="${editing}">
            <input type="hidden" name="id" value="<c:out value='${product.id}' />">
        </c:if>
        <div class="row g-3">
            <div class="col-md-6">
                <label class="form-label" for="name">Tên</label>
                <%-- Có lỗi thì thêm class is-invalid (viền đỏ). c:out in chữ người dùng gõ ở dạng chữ, chống chèn mã. --%>
                <input class="form-control ${not empty errors.name ? 'is-invalid' : ''}" id="name" name="name" value="<c:out value='${product.name}' />">
                <%-- Câu báo lỗi lấy từ Map errors mà controller gắn vào request. --%>
                <div class="invalid-feedback">${errors.name}</div>
            </div>
            <div class="col-md-3">
                <label class="form-label" for="category">Danh mục</label>
                <select class="form-select ${not empty errors.category ? 'is-invalid' : ''}" id="category" name="category">
                    <option value="">-- Chọn --</option>
                    <c:forEach var="cat" items="${categories}">
                        <option value="${cat}" ${cat == product.category ? 'selected' : ''}>${cat}</option>
                    </c:forEach>
                </select>
                <div class="invalid-feedback">${errors.category}</div>
            </div>
            <div class="col-md-3">
                <label class="form-label" for="price">Giá (₫)</label>
                <input class="form-control ${not empty errors.price ? 'is-invalid' : ''}" id="price" name="price" inputmode="numeric" value="<c:out value='${priceText}' />">
                <div class="invalid-feedback">${errors.price}</div>
            </div>
            <div class="col-12">
                <label class="form-label" for="details">Thông tin thêm (mỗi dòng một ý, cây nào có gì ghi nấy)</label>
                <textarea class="form-control ${not empty errors.details ? 'is-invalid' : ''}" id="details" name="details" rows="4" placeholder="Tuổi cây: 40 năm&#10;Chiều cao: 55 cm"><c:out value="${detailsText}" /></textarea>
                <div class="invalid-feedback">${errors.details}</div>
            </div>
            <div class="col-12">
                <span class="form-label d-block">Chọn ảnh</span>
                <c:if test="${not empty errors.image}"><div class="text-danger small">${errors.image}</div></c:if>
                <div class="picker">
                    <c:forEach var="i" begin="1" end="${imageCount}">
                        <c:set var="file" value="${i}.jpg" />
                        <label>
                            <input type="radio" name="image" value="${file}" ${product.image == file ? 'checked' : ''}>
                            <img src="<c:url value='/assets/pictures/' />${file}" alt="Ảnh ${i}" loading="lazy">
                        </label>
                    </c:forEach>
                </div>
            </div>
        </div>
        <div class="mt-4 d-flex gap-2">
            <button type="submit" class="btn btn-brand"><i class="bi bi-check-lg"></i> Lưu</button>
            <a class="btn btn-outline-secondary" href="<c:url value='/product/index' />">Hủy</a>
        </div>
    </form>
</t:view>

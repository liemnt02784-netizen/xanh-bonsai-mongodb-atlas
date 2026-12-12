<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="site-header">
    <div class="container d-flex flex-wrap align-items-center gap-3">
        <a class="brand" href="<c:url value='/' />">
            <i class="bi bi-tree-fill"></i>
            <span>Xanh Bonsai</span>
        </a>
        <nav class="d-flex gap-1">
            <a class="nav-pill" href="<c:url value='/' />"><i class="bi bi-house"></i> Trang chủ</a>
            <a class="nav-pill" href="<c:url value='/product/index' />"><i class="bi bi-grid"></i> Sản phẩm</a>
            <a class="nav-pill" href="<c:url value='/product/stats' />"><i class="bi bi-bar-chart"></i> Thống kê</a>
        </nav>
        <div class="ms-auto d-flex align-items-center gap-2">
            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <span class="hello"><i class="bi bi-person-circle"></i> <c:out value="${sessionScope.loginUser}" /></span>
                    <form action="<c:url value='/account/logout' />" method="post" class="m-0">
                        <button type="submit" class="btn btn-sm btn-outline-brand"><i class="bi bi-box-arrow-right"></i> Đăng xuất</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-sm btn-outline-brand" href="<c:url value='/account/register' />">Đăng ký</a>
                    <a class="btn btn-sm btn-brand" href="<c:url value='/account/login' />">Đăng nhập</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>

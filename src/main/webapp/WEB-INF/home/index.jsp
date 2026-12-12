<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:view title="Trang chủ">
    <section class="hero">
        <div class="hero-text">
            <h1>Một khoảng xanh, cho ngày chậm lại</h1>
            <p>Bonsai tuyển chọn cho bàn làm việc, hiên nhà và sân vườn.</p>
            <a class="btn btn-brand btn-lg" href="<c:url value='/product/index' />">Xem bộ sưu tập</a>
        </div>
        <img src="<c:url value='/assets/pictures/hero.jpg' />" alt="Cây bonsai trong chậu gốm trắng">
    </section>

    <h2 class="section-title">Chọn theo dáng cây</h2>
    <div class="row g-4">
        <c:forEach var="item" items="Thông:1,Tùng bách:9,Hoa và lá:21">
            <c:set var="name" value="${item.split(':')[0]}" />
            <c:url var="link" value="/product/index">
                <c:param name="category" value="${name}" />
            </c:url>
            <div class="col-md-4">
                <a class="category-card" href="${link}">
                    <img src="<c:url value='/assets/pictures/' />${item.split(':')[1]}.jpg" alt="${name}">
                    <span>${name}</span>
                </a>
            </div>
        </c:forEach>
    </div>
</t:view>

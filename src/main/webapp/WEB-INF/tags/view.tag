<%@ tag body-content="scriptless" pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" type="java.lang.String" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title><c:out value="${title}" /> | Xanh Bonsai</title>
        <%-- Để sẵn trong project: mạng yếu thì giao diện vẫn đủ --%>
        <link href="<c:url value='/assets/vendor/bootstrap.min.css' />" rel="stylesheet">
        <link href="<c:url value='/assets/vendor/bootstrap-icons.min.css' />" rel="stylesheet">
        <link href="<c:url value='/assets/vendor/fonts.css' />" rel="stylesheet">
        <link href="<c:url value='/assets/css/site.css' />" rel="stylesheet">
    </head>
    <body>
        <t:header />
        <main class="container py-4">
            <t:alert />
            <jsp:doBody />
        </main>
        <footer class="site-footer">
            <div class="container">Đồ án nhóm 3 · Phát triển Web với JSP &amp; Servlet · Dữ liệu trên MongoDB Atlas</div>
        </footer>
    </body>
</html>

<%@ page contentType="text/html" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<t:view title="Thống kê">
    <h1 class="section-title">Thống kê theo danh mục <small>${total} sản phẩm</small></h1>
    <p class="text-secondary">Tính ngay trong database bằng MongoDB Aggregation Pipeline ($group, $sort).</p>
    <c:if test="${empty stats}"><div class="empty">Chưa có dữ liệu.</div></c:if>
    <c:if test="${not empty stats}">
        <div class="form-card mb-4">
            <c:forEach var="s" items="${stats}">
                <div class="bar-row">
                    <span><c:out value="${s.category}" /></span>
                    <div class="bar-track"><div class="bar" style="width: ${s.count * 100 / maxCount}%"></div></div>
                    <strong>${s.count}</strong>
                </div>
            </c:forEach>
        </div>
        <div class="table-responsive form-card">
            <table class="table mb-0 align-middle">
                <thead><tr><th>Danh mục</th><th class="text-end">Số lượng</th><th class="text-end">Giá trung bình</th><th class="text-end">Thấp nhất</th><th class="text-end">Cao nhất</th></tr></thead>
                <tbody>
                    <c:forEach var="s" items="${stats}">
                        <tr>
                            <td><c:out value="${s.category}" /></td>
                            <td class="text-end">${s.count}</td>
                            <td class="text-end"><fmt:formatNumber value="${s.average}" pattern="#,##0" /> ₫</td>
                            <td class="text-end"><fmt:formatNumber value="${s.min}" pattern="#,##0" /> ₫</td>
                            <td class="text-end"><fmt:formatNumber value="${s.max}" pattern="#,##0" /> ₫</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </c:if>
</t:view>

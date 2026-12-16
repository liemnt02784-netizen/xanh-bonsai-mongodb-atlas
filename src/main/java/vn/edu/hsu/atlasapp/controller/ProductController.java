package vn.edu.hsu.atlasapp.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import vn.edu.hsu.atlasapp.dao.ProductDao;
import vn.edu.hsu.atlasapp.model.CategoryStat;
import vn.edu.hsu.atlasapp.model.Product;
import vn.edu.hsu.atlasapp.model.Review;

/**
 * CRUD sản phẩm, trang chi tiết, đánh giá sao, tìm kiếm, phân trang và thống kê.
 *
 * @author Nhóm 3
 */
// Nhận mọi đường dẫn /product/... (đã qua AuthFilter nên chắc chắn đã đăng nhập).
@WebServlet("/WEB-INF/product")
public final class ProductController extends HttpServlet {

    // Các hằng số dùng cho validate và phân trang.
    private static final int PAGE_SIZE = 12;
    private static final int IMAGE_COUNT = 30;
    private static final int MAX_DETAILS = 8;
    private static final List<String> CATEGORIES = List.of("Thông", "Tùng bách", "Hoa và lá");
    private static final BigDecimal MAX_PRICE = new BigDecimal("1000000000");
    private static final int MAX_COMMENT = 300;

    /** Dữ liệu mẫu: tên, danh mục, giá, thông tin thêm. Dòng thứ n dùng ảnh n.jpg. */
    private static final String[][] SAMPLES = {
        {"Thông năm lá cổ thụ", "Thông", "18500000", "Tuổi cây: 60 năm; Chiều cao: 70 cm; Dáng: Trực"},
        {"Thông lá bạc", "Thông", "7200000", "Tuổi cây: 25 năm; Chiều cao: 45 cm; Ánh sáng: Nắng buổi sáng"},
        {"Thông vàng thân rồng", "Thông", "12500000", "Tuổi cây: 45 năm; Dáng: Thân uốn rồng; Chậu: Gốm nâu chữ nhật"},
        {"Thông trăng tròn", "Thông", "4500000", "Chiều cao: 30 cm; Hợp đặt ở: Phòng khách, góc thiền"},
        {"Thông đen dáng chữ S", "Thông", "9800000", "Tuổi cây: 35 năm; Dáng: Chữ S; Tưới nước: 2 ngày một lần"},
        {"Thông lùn tán xòe", "Thông", "6300000", "Chiều cao: 38 cm; Dáng: Tán xòe ngang; Chậu: Đất nung tròn"},
        {"Thông xanh sân thượng", "Thông", "3900000", "Chịu gió: Tốt; Ánh sáng: Nắng cả ngày"},
        {"Tùng chậu đen để bàn", "Tùng bách", "2400000", "Chiều cao: 25 cm; Hợp đặt ở: Bàn trà, ban công"},
        {"Tùng thân lũa trăm năm", "Tùng bách", "48000000", "Tuổi cây: 100 năm; Dáng: Thân lũa; Chăm sóc: Có thợ đến cắt tỉa 2 lần/năm"},
        {"Tùng rễ nổi", "Tùng bách", "11000000", "Tuổi cây: 40 năm; Dáng: Rễ nổi; Chậu: Đất nung tròn"},
        {"Tùng thác đổ", "Tùng bách", "15900000", "Tuổi cây: 50 năm; Dáng: Thác đổ; Tưới nước: Mỗi ngày vào sáng sớm"},
        {"Bách tán xanh ngọc", "Tùng bách", "6700000", "Chiều cao: 50 cm; Chậu: Gốm trắng vuông bo góc"},
        {"Tùng bệ đá", "Tùng bách", "21000000", "Tuổi cây: 70 năm; Tặng kèm: Bệ đá; Giao hàng: Nội thành, 2 người khiêng"},
        {"Tùng gió lùa chậu ngọc", "Tùng bách", "13400000", "Dáng: Gió lùa; Chậu: Men xanh ngọc"},
        {"Tùng mini nhà kính", "Tùng bách", "1900000", "Chiều cao: 20 cm; Độ khó: Dễ chăm"},
        {"Tùng tháp chín tầng", "Tùng bách", "32000000", "Tuổi cây: 80 năm; Số tầng tán: 9; Chiều cao: 95 cm"},
        {"Tùng cành bay", "Tùng bách", "5200000", "Dáng: Một cành vươn dài; Chậu: Gốm đen cao chân"},
        {"Tùng mây bạc", "Tùng bách", "8600000", "Tuổi cây: 30 năm; Màu lá: Xanh bạc"},
        {"Cổ thụ rễ bám đất", "Hoa và lá", "16800000", "Tuổi cây: 55 năm; Dáng: Rễ bám; Chiều cao: 80 cm"},
        {"Lá đỏ mùa thu", "Hoa và lá", "10500000", "Mùa đẹp nhất: Tháng 10 đến tháng 12; Tuổi cây: 30 năm"},
        {"Hoa giấy tím", "Hoa và lá", "5600000", "Mùa hoa: Gần như quanh năm; Màu hoa: Tím; Ánh sáng: Nắng cả ngày"},
        {"Sâm si để bàn", "Hoa và lá", "450000", "Chiều cao: 22 cm; Độ khó: Rất dễ chăm; Hợp làm quà: Có"},
        {"Mai vàng ngày Tết", "Hoa và lá", "14200000", "Mùa hoa: Tết Nguyên đán; Màu hoa: Vàng; Lặt lá: Trước Tết khoảng 15 ngày"},
        {"Đôi gốc lá phong", "Hoa và lá", "9400000", "Số gốc: 2; Màu lá: Xanh chuyển đỏ"},
        {"Cây xanh năm tầng", "Hoa và lá", "7800000", "Số tầng tán: 5; Chiều cao: 60 cm; Chậu: Sứ trắng"},
        {"Tán dù lá nhỏ", "Hoa và lá", "3600000", "Dáng: Tán dù; Chiều cao: 35 cm"},
        {"Cây thế chậu sứ hoa", "Hoa và lá", "12900000", "Số tầng tán: 8; Chậu: Sứ vẽ hoa xanh; Hợp đặt ở: Sân trước nhà"},
        {"Tán tròn chậu men đen", "Hoa và lá", "2800000", "Dáng: Tán tròn; Chậu: Men đen bóng"},
        {"Cành thưa bát xanh", "Hoa và lá", "1500000", "Dáng: Văn nhân; Hợp đặt ở: Bàn làm việc"},
        {"Cây non lá xanh", "Hoa và lá", "690000", "Tuổi cây: 3 năm; Độ khó: Dễ chăm; Hợp với: Người mới chơi"}
    };

    /** Đánh giá mẫu: số thứ tự cây (từ 1), người đánh giá, số sao, lời bình. */
    private static final String[][] SAMPLE_REVIEWS = {
        {"1", "lan.nguyen", "5", "Cây khỏe, dáng đẹp hơn trong ảnh. Giao hàng cẩn thận."},
        {"1", "minhtuan", "4", "Đẹp, nhưng chậu hơi nặng, cần hai người khiêng."},
        {"2", "hoa.tran", "4", "Lá bạc rất lạ mắt, đặt ở ban công hợp."},
        {"9", "anh.pham", "5", "Thân lũa đẹp xuất sắc, đáng tiền."},
        {"9", "lan.nguyen", "5", "Thợ đến cắt tỉa đúng hẹn."},
        {"11", "quocbao", "3", "Dáng đẹp nhưng cần tưới mỗi ngày, hơi mất công."},
        {"15", "hoa.tran", "5", "Nhỏ xinh, để bàn làm việc rất hợp."},
        {"21", "minhtuan", "4", "Hoa nở nhiều, màu tím đẹp."},
        {"22", "quocbao", "5", "Giá rẻ, dễ chăm, mua làm quà rất ổn."},
        {"22", "anh.pham", "4", "Cây nhỏ hơn mình nghĩ nhưng khỏe."},
        {"23", "lan.nguyen", "5", "Tết nở đúng dịp, cả nhà thích."}
    };

    @Override
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // action do FrontController tách từ đường dẫn, ví dụ /product/create -> "create".
        String action = (String) request.getAttribute("action");
        // Gắn sẵn danh mục và số ảnh để form.jsp, index.jsp dùng.
        request.setAttribute("categories", CATEGORIES);
        request.setAttribute("imageCount", IMAGE_COUNT);
        // POST = các việc GHI dữ liệu. Xóa chỉ nhận POST nên một đường link GET không xóa nhầm được.
        if ("POST".equals(request.getMethod())) {
            switch (action) {
                case "create" -> save(request, response, false);
                case "update" -> save(request, response, true);
                case "delete" -> delete(request, response);
                case "seed" -> seed(request, response);
                case "review" -> review(request, response);
                default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
            return;
        }
        switch (action) {
            // GET = các việc chỉ ĐỌC hoặc mở form.
            case "index" -> index(request, response);
            case "create" -> showForm(request, response, new Product(), false, "", "");
            case "detail" -> detail(request, response);
            case "edit" -> {
                Optional<Product> product = dao().findById(request.getParameter("id"));
                if (product.isEmpty()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                } else {
                    showForm(request, response, product.get(), true,
                            product.get().getPrice().toPlainString(), detailsToText(product.get().getDetails()));
                }
            }
            case "confirmDelete" -> {
                Optional<Product> product = dao().findById(request.getParameter("id"));
                if (product.isEmpty()) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                } else {
                    request.setAttribute("product", product.get());
                    ControllerHelper.view(request, response, "confirmDelete");
                }
            }
            case "stats" -> stats(request, response);
            default -> response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    /** Lấy DAO sản phẩm dùng chung (AppListener tạo lúc bật web). Controller KHÔNG gọi MongoDB trực tiếp. */
    private ProductDao dao() {
        return (ProductDao) getServletContext().getAttribute("productDao");
    }

    private void index(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Đọc các tham số trên đường dẫn: ?q=...&category=...&sort=...&page=...
        String keyword = ControllerHelper.param(request, "q");
        String category = ControllerHelper.param(request, "category");
        String sort = ControllerHelper.param(request, "sort");
        String pageParam = ControllerHelper.param(request, "page");
        // Có chữ tìm kiếm thì thử Atlas Search trước; không ra kết quả thì tìm thường
        long total = keyword.isEmpty() ? 0 : dao().smartCount(keyword, category);
        boolean smart = total > 0;
        if (!smart) {
            total = dao().count(keyword, category);
        }
        // Số trang = tổng chia 12, làm tròn lên, ít nhất 1 trang.
        int pageCount = (int) Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        // Số trang không hợp lệ thì về trang 1; lớn quá thì về trang cuối.
        int page = pageParam.matches("\\d{1,6}") ? Integer.parseInt(pageParam) : 1;
        page = Math.min(Math.max(page, 1), pageCount);

        // Gắn dữ liệu vào request; index.jsp đọc lại bằng ${products}, ${page}, ${total}...
        request.setAttribute("products", smart
                ? dao().smartSearch(keyword, category, sort, page, PAGE_SIZE)
                : dao().search(keyword, category, sort, page, PAGE_SIZE));
        request.setAttribute("smart", smart);
        request.setAttribute("q", keyword);
        request.setAttribute("category", category);
        request.setAttribute("sort", sort);
        request.setAttribute("page", page);
        request.setAttribute("pageCount", pageCount);
        request.setAttribute("total", total);
        // Cửa hàng trống thì JSP hiện nút "Nạp dữ liệu mẫu".
        request.setAttribute("emptyShop", total == 0 && keyword.isEmpty() && category.isEmpty());
        ControllerHelper.view(request, response, "index");
    }

    /** Trang chi tiết một cây, kèm tối đa 4 cây cùng danh mục. */
    private void detail(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Tìm cây theo id trên đường dẫn; không thấy thì 404.
        Optional<Product> found = dao().findById(request.getParameter("id"));
        if (found.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Product product = found.get();
        List<Product> related = dao().search("", product.getCategory(), "", 1, 5).stream()
                .filter(p -> !p.getId().equals(product.getId())).limit(4).toList();
        request.setAttribute("product", product);
        request.setAttribute("related", related);
        // Người đang xem đã chấm cây này chưa? Rồi thì JSP ẩn form đánh giá.
        String me = (String) request.getSession().getAttribute("loginUser");
        request.setAttribute("reviewed",
                product.getReviews().stream().anyMatch(r -> r.getUsername().equals(me)));
        ControllerHelper.view(request, response, "detail");
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Product product,
            boolean editing, String priceText, String detailsText) throws ServletException, IOException {
        request.setAttribute("product", product);
        // editing = true: đang sửa cây cũ; false: thêm cây mới (form.jsp đổi tiêu đề và đường gửi).
        request.setAttribute("editing", editing);
        request.setAttribute("priceText", priceText);
        request.setAttribute("detailsText", detailsText);
        ControllerHelper.view(request, response, "form");
    }

    /** Dùng chung cho tạo mới và cập nhật. */
    private void save(HttpServletRequest request, HttpServletResponse response, boolean editing)
            throws ServletException, IOException {
        // Lấy chữ người dùng gõ ở từng ô của form.
        String name = ControllerHelper.param(request, "name");
        String category = ControllerHelper.param(request, "category");
        String priceText = ControllerHelper.param(request, "price");
        String image = ControllerHelper.param(request, "image");
        String detailsText = ControllerHelper.param(request, "details");

        // VALIDATE: ô nào sai thì thêm một cặp (tên ô, câu báo lỗi). Rỗng = nhập đúng hết.
        Map<String, String> errors = new LinkedHashMap<>();
        if (name.length() < 2 || name.length() > 100) {
            errors.put("name", "Tên từ 2 đến 100 ký tự.");
        }
        // Danh mục phải là 1 trong 3 danh mục có sẵn (không tin giá trị gửi từ trình duyệt).
        if (!CATEGORIES.contains(category)) {
            errors.put("category", "Hãy chọn danh mục.");
        }
        // Giá chỉ gồm 1-10 chữ số mới đổi sang số; gõ chữ, số âm, dấu chấm đều thành null.
        // BigDecimal để tính tiền chính xác (double dễ sai lẻ).
        BigDecimal price = priceText.matches("\\d{1,10}") ? new BigDecimal(priceText) : null;
        if (price == null || price.signum() <= 0 || price.compareTo(MAX_PRICE) > 0) {
            errors.put("price", "Giá là số nguyên từ 1 đến 1000000000 (không dấu chấm).");
        }
        // Chỉ nhận tên file ảnh có sẵn (1.jpg đến 30.jpg)
        if (!image.isEmpty() && !image.matches("([1-9]|[12]\\d|30)\\.jpg")) {
            errors.put("image", "Ảnh không hợp lệ.");
        }

        // Thông tin thêm: mỗi dòng "Tên: giá trị". Mỗi cây một kiểu, đây là chỗ MongoDB linh hoạt hơn bảng SQL.
        Map<String, String> details = parseDetails(detailsText, "\\R");
        if (details == null) {
            errors.put("details", "Mỗi dòng viết \"Tên: giá trị\", tên chỉ gồm chữ và số, tối đa "
                    + MAX_DETAILS + " dòng.");
        }

        // Gom các ô thành object Product. Thêm mới thì id = null để MongoDB tự sinh _id.
        Product product = new Product(editing ? ControllerHelper.param(request, "id") : null,
                name, category, price, image);
        if (details != null) {
            product.setDetails(details);
        }
        // Có lỗi: trả 422, gắn errors cho form.jsp hiện dưới từng ô, KHÔNG ghi gì xuống Atlas.
        if (!errors.isEmpty()) {
            response.setStatus(422);
            request.setAttribute("errors", errors);
            showForm(request, response, product, editing, priceText, detailsText);
            return;
        }
        // Nhập đúng hết: sửa (updateOne) hoặc thêm (insertOne) qua DAO.
        if (editing) {
            if (!dao().update(product)) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            ControllerHelper.flash(request, "success", "Đã cập nhật " + name + ".");
        } else {
            dao().insert(product);
            ControllerHelper.flash(request, "success", "Đã thêm " + name + ".");
        }
        // Mẫu PRG (Post/Redirect/Get): ghi xong chuyển trang, bấm F5 không thêm cây lần nữa.
        ControllerHelper.redirect(request, response, "/product/index");
    }

    /**
     * Tách "Tên: giá trị" thành map. Tên chỉ gồm chữ, số, khoảng trắng nên không chứa
     * dấu chấm hay $ (hai ký tự có nghĩa đặc biệt trong tên trường của MongoDB).
     *
     * @return map theo đúng thứ tự nhập, hoặc null khi có dòng sai
     */
    private static Map<String, String> parseDetails(String text, String separator) {
        Map<String, String> details = new LinkedHashMap<>();
        for (String line : text.split(separator)) {
            if (line.isBlank()) {
                continue;
            }
            String[] pair = line.split(":", 2);
            if (pair.length < 2 || !pair[0].trim().matches("[\\p{L}\\p{M}\\d ]{1,40}")
                    || pair[1].isBlank() || pair[1].trim().length() > 200) {
                return null;
            }
            details.put(pair[0].trim(), pair[1].trim());
        }
        return details.size() > MAX_DETAILS ? null : details;
    }

    /** Ngược lại với parseDetails: map thành chữ nhiều dòng để điền sẵn vào form sửa. */
    private static String detailsToText(Map<String, String> details) {
        List<String> lines = new ArrayList<>();
        details.forEach((key, value) -> lines.add(key + ": " + value));
        return String.join("\n", lines);
    }

    /** Trang hỏi lại có hai nút cùng tên action: "Có, xóa" gửi yes, "Không" gửi no. */
    private void delete(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Nút "Không" gửi action=no thì không xóa
        if ("yes".equals(request.getParameter("action"))) {
            // deleteById trả false khi cây đã bị người khác xóa trước.
            boolean deleted = dao().deleteById(ControllerHelper.param(request, "id"));
            ControllerHelper.flash(request, deleted ? "success" : "danger",
                    deleted ? "Đã xóa sản phẩm." : "Sản phẩm không còn tồn tại.");
        }
        ControllerHelper.redirect(request, response, "/product/index");
    }

    /** Khách chấm sao và để lại lời bình cho một cây. */
    private void review(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String id = ControllerHelper.param(request, "id");
        Optional<Product> found = dao().findById(id);
        if (found.isEmpty()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String ratingText = ControllerHelper.param(request, "rating");
        String comment = ControllerHelper.param(request, "comment");
        String error = null;
        // VALIDATE: số sao 1-5, lời bình tối đa 300 ký tự.
        if (!ratingText.matches("[1-5]")) {
            error = "Hãy chọn từ 1 đến 5 sao.";
        } else if (comment.length() > MAX_COMMENT) {
            error = "Lời bình tối đa " + MAX_COMMENT + " ký tự.";
        }
        if (error != null) {
            response.setStatus(422);
            request.setAttribute("reviewError", error);
            request.setAttribute("ratingText", ratingText);
            request.setAttribute("commentText", comment);
            detail(request, response);
            return;
        }
        String me = (String) request.getSession().getAttribute("loginUser");
        // Tên người chấm lấy từ phiên, không lấy từ form, nên không ai chấm giả danh người khác được.
        // addReview trả false nếu người này đã chấm cây này rồi.
        boolean added = dao().addReview(id, new Review(me, Integer.parseInt(ratingText), comment, Instant.now()));
        ControllerHelper.flash(request, added ? "success" : "warning",
                added ? "Cảm ơn bạn đã đánh giá." : "Bạn đã đánh giá cây này rồi.");
        ControllerHelper.redirect(request, response, "/product/detail?id=" + found.get().getId());
    }

    private void stats(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Hai phép thống kê đều do MongoDB tính (aggregation), Java chỉ nhận kết quả.
        List<CategoryStat> stats = dao().statsByCategory();
        request.setAttribute("stats", stats);
        request.setAttribute("maxCount", stats.stream().mapToLong(CategoryStat::getCount).max().orElse(1));
        request.setAttribute("total", stats.stream().mapToLong(CategoryStat::getCount).sum());
        request.setAttribute("topRated", dao().topRated(5));
        ControllerHelper.view(request, response, "stats");
    }

    /** Nạp dữ liệu mẫu, chỉ khi cửa hàng đang trống. */
    private void seed(HttpServletRequest request, HttpServletResponse response) throws IOException {
        // Chỉ nạp khi cửa hàng trống: bấm hai lần không bị nhân đôi dữ liệu.
        if (dao().count("", "") == 0) {
            List<Product> samples = new ArrayList<>();
            for (int i = 0; i < SAMPLES.length; i++) {
                String[] s = SAMPLES[i];
                Product p = new Product(null, s[0], s[1], new BigDecimal(s[2]), (i + 1) + ".jpg");
                p.setDetails(parseDetails(s[3], ";"));
                samples.add(p);
            }
            // Gắn sẵn vài đánh giá để trang danh sách và thống kê có số liệu ngay
            Instant at = Instant.now().minus(Duration.ofDays(SAMPLE_REVIEWS.length));
            for (String[] r : SAMPLE_REVIEWS) {
                Product p = samples.get(Integer.parseInt(r[0]) - 1);
                int rating = Integer.parseInt(r[2]);
                p.getReviews().add(new Review(r[1], rating, r[3], at));
                p.setRatingCount(p.getRatingCount() + 1);
                p.setRatingSum(p.getRatingSum() + rating);
                at = at.plus(Duration.ofDays(1));
            }
            // insertMany: gửi cả 30 cây lên Atlas trong MỘT lệnh.
            dao().insertAll(samples);
            ControllerHelper.flash(request, "success", "Đã nạp " + SAMPLES.length + " cây mẫu.");
        }
        ControllerHelper.redirect(request, response, "/product/index");
    }
}

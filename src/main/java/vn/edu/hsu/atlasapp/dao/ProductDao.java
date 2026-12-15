package vn.edu.hsu.atlasapp.dao;

import java.util.List;
import java.util.Optional;
import vn.edu.hsu.atlasapp.model.CategoryStat;
import vn.edu.hsu.atlasapp.model.Product;
import vn.edu.hsu.atlasapp.model.Review;

/**
 * Hợp đồng truy cập dữ liệu sản phẩm (collection {@code products}).
 *
 * <p>Driver MongoDB ném ngoại lệ unchecked nên các hàm không có {@code throws}.</p>
 *
 * @author Nhóm 3
 */
public interface ProductDao {

    /**
     * Tìm theo tên và danh mục, có sắp xếp và phân trang.
     *
     * @param keyword một phần tên, rỗng thì bỏ qua
     * @param category danh mục, rỗng thì lấy tất cả
     * @param sort "price_asc", "price_desc" hoặc mặc định theo tên
     * @param page trang bắt đầu từ 1
     * @param pageSize số sản phẩm mỗi trang
     * @return danh sách, không trả null
     */
    List<Product> search(String keyword, String category, String sort, int page, int pageSize);

    /**
     * Đếm số sản phẩm khớp điều kiện.
     *
     * @param keyword một phần tên
     * @param category danh mục
     * @return số document
     */
    long count(String keyword, String category);

    /**
     * Tìm theo id.
     *
     * @param id chuỗi hex của _id; sai định dạng ObjectId thì trả rỗng
     * @return Optional chứa sản phẩm nếu tồn tại
     */
    Optional<Product> findById(String id);

    /**
     * Thêm sản phẩm mới.
     *
     * @param product sản phẩm hợp lệ
     * @return id do MongoDB sinh
     */
    String insert(Product product);

    /**
     * Thêm nhiều sản phẩm trong một lần gửi lên Atlas.
     *
     * @param products danh sách sản phẩm hợp lệ, không rỗng
     */
    void insertAll(List<Product> products);

    /**
     * Cập nhật theo id.
     *
     * @param product sản phẩm có id
     * @return true khi tìm thấy document
     */
    boolean update(Product product);

    /**
     * Xóa theo id.
     *
     * @param id chuỗi hex của _id
     * @return true khi xóa đúng một document
     */
    boolean deleteById(String id);

    /**
     * Thống kê số lượng, giá trung bình, thấp nhất, cao nhất theo danh mục.
     *
     * @return mỗi danh mục một dòng, nhiều sản phẩm nhất đứng đầu
     */
    List<CategoryStat> statsByCategory();

    /**
     * Thêm một đánh giá vào mảng reviews của sản phẩm. Mỗi tài khoản chỉ đánh giá
     * một lần cho mỗi cây.
     *
     * @param productId chuỗi hex của _id
     * @param review đánh giá hợp lệ
     * @return true khi thêm được; false khi tài khoản này đã đánh giá cây rồi
     */
    boolean addReview(String productId, Review review);

    /**
     * Các cây có điểm đánh giá trung bình cao nhất.
     *
     * @param limit số cây tối đa
     * @return sản phẩm (chỉ có id, tên, ảnh, ratingCount, ratingSum), điểm cao đứng đầu
     */
    List<Product> topRated(int limit);

    /**
     * Tìm "thông minh" bằng Atlas Search: gõ không dấu, sai một chữ vẫn ra.
     * Chỉ chạy được trên MongoDB Atlas có search index; nơi khác trả rỗng.
     *
     * @param keyword chữ người dùng gõ, không rỗng
     * @param category danh mục, rỗng thì lấy tất cả
     * @param sort "price_asc", "price_desc", hoặc rỗng để xếp theo độ khớp
     * @param page trang bắt đầu từ 1
     * @param pageSize số sản phẩm mỗi trang
     * @return danh sách; rỗng khi không có kết quả hoặc Atlas Search chưa sẵn sàng
     */
    List<Product> smartSearch(String keyword, String category, String sort, int page, int pageSize);

    /**
     * Đếm kết quả của {@link #smartSearch}.
     *
     * @param keyword chữ người dùng gõ
     * @param category danh mục
     * @return số kết quả, 0 khi Atlas Search chưa sẵn sàng
     */
    long smartCount(String keyword, String category);
}

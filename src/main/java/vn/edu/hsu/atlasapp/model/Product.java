package vn.edu.hsu.atlasapp.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Sản phẩm (cây bonsai) lưu trong collection {@code products} của MongoDB Atlas.
 *
 * <p>Đề yêu cầu id, name, category, price. Nhóm thêm {@code image} (tên file ảnh)
 * và {@code details} (thông tin thêm, mỗi cây có thể khác nhau) để minh họa
 * schema linh hoạt: thêm trường mới không cần sửa "bảng".</p>
 *
 * @author Nhóm 3
 */
public class Product {

    private String id;
    private String name;
    private String category;
    private BigDecimal price;
    private String image;
    private Map<String, String> details = new LinkedHashMap<>();

    /** Tạo sản phẩm rỗng (dùng cho form tạo mới). */
    public Product() {
    }

    /**
     * Tạo sản phẩm đầy đủ dữ liệu.
     *
     * @param id chuỗi hex của _id, null nếu chưa lưu
     * @param name tên sản phẩm
     * @param category danh mục
     * @param price giá (VND), lớn hơn 0
     * @param image tên file ảnh trong assets/pictures, có thể rỗng
     */
    public Product(String id, String name, String category, BigDecimal price, String image) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.image = image;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getName() { return name; }

    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }

    public void setCategory(String category) { this.category = category; }

    public BigDecimal getPrice() { return price; }

    public void setPrice(BigDecimal price) { this.price = price; }

    public String getImage() { return image; }

    public void setImage(String image) { this.image = image; }

    /** Thông tin thêm dạng tên - giá trị, ví dụ "Tuổi cây" - "40 năm". */
    public Map<String, String> getDetails() { return details; }

    public void setDetails(Map<String, String> details) { this.details = details; }
}

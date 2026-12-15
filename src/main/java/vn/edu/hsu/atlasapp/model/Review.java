package vn.edu.hsu.atlasapp.model;

import java.time.Instant;
import java.util.Date;

/**
 * Một lượt đánh giá của khách cho một cây.
 *
 * <p>Đánh giá không nằm ở collection riêng mà nằm luôn trong document sản phẩm,
 * trong mảng {@code reviews}. Bên SQL Server phải tạo thêm bảng Review và JOIN.</p>
 *
 * @author Nhóm 3
 */
public class Review {

    private final String username;
    private final int rating;
    private final String comment;
    private final Instant createdAt;

    /**
     * Tạo một lượt đánh giá.
     *
     * @param username người đánh giá
     * @param rating số sao từ 1 đến 5
     * @param comment lời bình, có thể rỗng
     * @param createdAt thời điểm đánh giá
     */
    public Review(String username, int rating, String comment, Instant createdAt) {
        this.username = username;
        this.rating = rating;
        this.comment = comment;
        this.createdAt = createdAt;
    }

    public String getUsername() { return username; }

    public int getRating() { return rating; }

    public String getComment() { return comment; }

    public Instant getCreatedAt() { return createdAt; }

    /** Dạng Date để thẻ fmt:formatDate của JSTL định dạng được. */
    public Date getCreatedDate() { return createdAt == null ? null : Date.from(createdAt); }
}

package vn.edu.hsu.atlasapp.dao;

import com.mongodb.MongoCommandException;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Sorts;
import com.mongodb.client.model.Updates;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;
import vn.edu.hsu.atlasapp.config.MongoConfig;
import vn.edu.hsu.atlasapp.model.CategoryStat;
import vn.edu.hsu.atlasapp.model.Product;
import vn.edu.hsu.atlasapp.model.Review;

/**
 * Cài đặt {@link ProductDao} bằng MongoDB Java driver (thay cho JDBC + SQL).
 *
 * @author Nhóm 3
 */
public class MongoProductDao implements ProductDao {

    /** Tên search index của Atlas Search trên collection products. */
    private static final String SEARCH_INDEX = "timkiem";

    /**
     * Định nghĩa search index: chỉ đánh chỉ mục trường name, với bộ phân tích
     * "khongdau" gồm chữ thường (lowercase) và bỏ dấu (icuFolding), nên
     * "tung" tìm ra "Tùng", "thong" tìm ra "Thông".
     */
    private static final Document SEARCH_DEFINITION = Document.parse("""
            { "analyzer": "khongdau", "searchAnalyzer": "khongdau",
              "mappings": { "dynamic": false,
                            "fields": { "name": { "type": "string", "analyzer": "khongdau" } } },
              "analyzers": [ { "name": "khongdau",
                               "tokenizer": { "type": "standard" },
                               "tokenFilters": [ { "type": "lowercase" }, { "type": "icuFolding" } ] } ] }
            """);

    /** Đã thử tạo search index chưa (chỉ thử một lần mỗi lần bật web). */
    private volatile boolean searchIndexTried;

    /** false khi máy chủ không có Atlas Search (ví dụ MongoDB cài trên máy). */
    private volatile boolean searchSupported = true;

    /** Collection products trên Atlas (giống một bảng trong SQL). */
    private MongoCollection<Document> products() {
        return MongoConfig.getDatabase().getCollection("products");
    }

    @Override
    public List<Product> search(String keyword, String category, String sort, int page, int pageSize) {
        // Chọn cách sắp xếp (giống ORDER BY). Thêm _id để thứ tự luôn cố định khi trùng giá/tên.
        Bson order = switch (sort == null ? "" : sort) {
            case "price_asc" -> Sorts.ascending("price", "_id");
            case "price_desc" -> Sorts.descending("price", "_id");
            default -> Sorts.ascending("name", "_id");
        };
        List<Product> result = new ArrayList<>();
        // skip + limit tương đương OFFSET ... FETCH NEXT của SQL Server
        for (Document d : products().find(filter(keyword, category))
                .sort(order).skip((page - 1) * pageSize).limit(pageSize)) {
            result.add(toProduct(d));
        }
        return result;
    }

    @Override
    public long count(String keyword, String category) {
        // countDocuments: đếm số document khớp điều kiện (giống SELECT COUNT(*)).
        return products().countDocuments(filter(keyword, category));
    }

    @Override
    public Optional<Product> findById(String id) {
        // id gõ bậy trên đường dẫn thì trả "không có", tránh lỗi 500.
        if (id == null || !ObjectId.isValid(id)) {
            return Optional.empty();
        }
        // find(_id = id).first(): giống SELECT * FROM products WHERE id = ?
        Document d = products().find(Filters.eq("_id", new ObjectId(id))).first();
        return Optional.ofNullable(d).map(this::toProduct);
    }

    @Override
    public String insert(Product p) {
        // Đổi Product thành document rồi insertOne (giống INSERT INTO). MongoDB tự sinh _id.
        Document d = toDocument(p);
        products().insertOne(d);
        return d.getObjectId("_id").toHexString();
    }

    @Override
    public void insertAll(List<Product> list) {
        // insertMany: thêm nhiều document trong một lần gửi.
        products().insertMany(list.stream().map(this::toDocument).toList());
    }

    @Override
    public boolean update(Product p) {
        if (p.getId() == null || !ObjectId.isValid(p.getId())) {
            return false;
        }
        // updateOne + $set: chỉ đặt lại các trường liệt kê (giống UPDATE ... SET ... WHERE id = ?).
        // Mảng reviews và điểm đánh giá không bị đụng tới.
        return products().updateOne(Filters.eq("_id", new ObjectId(p.getId())), Updates.combine(
                Updates.set("name", p.getName()),
                Updates.set("category", p.getCategory()),
                Updates.set("price", new Decimal128(p.getPrice())),
                Updates.set("image", p.getImage()),
                Updates.set("details", new Document(p.getDetails())))).getMatchedCount() == 1;
    }

    @Override
    public boolean deleteById(String id) {
        if (id == null || !ObjectId.isValid(id)) {
            return false;
        }
        // deleteOne: xóa một document (giống DELETE FROM ... WHERE id = ?).
        return products().deleteOne(Filters.eq("_id", new ObjectId(id))).getDeletedCount() == 1;
    }

    @Override
    public List<CategoryStat> statsByCategory() {
        // Aggregation Pipeline: giống GROUP BY category trong SQL
        List<Bson> pipeline = List.of(
                Aggregates.group("$category",
                        Accumulators.sum("count", 1),
                        Accumulators.avg("average", "$price"),
                        Accumulators.min("min", "$price"),
                        Accumulators.max("max", "$price")),
                // Sắp danh mục nhiều cây nhất lên đầu.
                Aggregates.sort(Sorts.descending("count")));
        List<CategoryStat> result = new ArrayList<>();
        // aggregate: gửi cả pipeline cho MongoDB tính trên máy chủ, Java chỉ đọc kết quả.
        for (Document d : products().aggregate(pipeline)) {
            result.add(new CategoryStat(d.getString("_id"),
                    ((Number) d.get("count")).longValue(),
                    decimal(d.get("average")).setScale(0, RoundingMode.HALF_UP),
                    decimal(d.get("min")),
                    decimal(d.get("max"))));
        }
        return result;
    }

    @Override
    public boolean addReview(String productId, Review r) {
        if (productId == null || !ObjectId.isValid(productId)) {
            return false;
        }
        // Một lệnh duy nhất, MongoDB làm trọn vẹn (atomic) trên một document:
        //  - điều kiện: đúng cây này VÀ trong mảng reviews chưa có username này
        //  - $push thêm đánh giá vào cuối mảng, $inc cộng dồn số lượt và tổng số sao
        Bson filter = Filters.and(
                Filters.eq("_id", new ObjectId(productId)),
                Filters.ne("reviews.username", r.getUsername()));
        Bson change = Updates.combine(
                Updates.push("reviews", toDocument(r)),
                Updates.inc("ratingCount", 1),
                Updates.inc("ratingSum", r.getRating()));
        // Sửa được 1 document = thêm đánh giá thành công; 0 = đã chấm rồi hoặc không có cây.
        return products().updateOne(filter, change).getModifiedCount() == 1;
    }

    @Override
    public List<Product> topRated(int limit) {
        // $unwind tách mảng reviews: mỗi đánh giá thành một dòng (giống JOIN ra bảng con),
        // rồi $group gom lại theo cây để tính điểm trung bình.
        List<Bson> pipeline = List.of(
                Aggregates.unwind("$reviews"),
                Aggregates.group("$_id",
                        Accumulators.first("name", "$name"),
                        Accumulators.first("image", "$image"),
                        Accumulators.avg("average", "$reviews.rating"),
                        Accumulators.sum("count", 1),
                        Accumulators.sum("sum", "$reviews.rating")),
                Aggregates.sort(Sorts.orderBy(Sorts.descending("average", "count"), Sorts.ascending("name"))),
                // Chỉ lấy top N cây (trang thống kê lấy 5).
                Aggregates.limit(limit));
        List<Product> result = new ArrayList<>();
        for (Document d : products().aggregate(pipeline)) {
            Product p = new Product(d.getObjectId("_id").toHexString(), d.getString("name"),
                    null, null, d.getString("image"));
            p.setRatingCount(((Number) d.get("count")).intValue());
            p.setRatingSum(((Number) d.get("sum")).intValue());
            result.add(p);
        }
        return result;
    }

    @Override
    public List<Product> smartSearch(String keyword, String category, String sort, int page, int pageSize) {
        List<Bson> pipeline = new ArrayList<>(searchStages(keyword, category));
        // Không chọn sắp xếp thì giữ thứ tự độ khớp mà $search trả về
        if ("price_asc".equals(sort)) {
            pipeline.add(Aggregates.sort(Sorts.ascending("price", "_id")));
        } else if ("price_desc".equals(sort)) {
            pipeline.add(Aggregates.sort(Sorts.descending("price", "_id")));
        }
        pipeline.add(Aggregates.skip((page - 1) * pageSize));
        pipeline.add(Aggregates.limit(pageSize));
        List<Product> result = new ArrayList<>();
        // Máy chủ không có Atlas Search thì trả rỗng, controller tự chuyển sang tìm thường.
        if (!prepareSearch()) {
            return result;
        }
        try {
            for (Document d : products().aggregate(pipeline)) {
                result.add(toProduct(d));
            }
        } catch (MongoCommandException e) {
            searchSupported = false; // máy chủ không hiểu $search: dùng cách tìm thường
        }
        return result;
    }

    @Override
    public long smartCount(String keyword, String category) {
        if (!prepareSearch()) {
            return 0;
        }
        List<Bson> pipeline = new ArrayList<>(searchStages(keyword, category));
        // Đếm số kết quả của $search để tính số trang.
        pipeline.add(Aggregates.count("n"));
        try {
            Document d = products().aggregate(pipeline).first();
            return d == null ? 0 : ((Number) d.get("n")).longValue();
        } catch (MongoCommandException e) {
            searchSupported = false;
            return 0;
        }
    }

    /**
     * Trạm $search của Atlas Search: tìm trong name, cho phép sai 1 ký tự (fuzzy).
     * Sau đó lọc danh mục bằng $match như bình thường.
     */
    private List<Bson> searchStages(String keyword, String category) {
        Document text = new Document("query", keyword.trim())
                .append("path", "name")
                // fuzzy maxEdits 1: gõ sai, thiếu hoặc thừa 1 ký tự vẫn ra.
                .append("fuzzy", new Document("maxEdits", 1));
        List<Bson> stages = new ArrayList<>();
        stages.add(new Document("$search", new Document("index", SEARCH_INDEX).append("text", text)));
        if (category != null && !category.isBlank()) {
            stages.add(Aggregates.match(Filters.eq("category", category)));
        }
        return stages;
    }

    /**
     * Lần đầu tìm kiếm thì thử tạo search index. Atlas cần khoảng một phút để dựng
     * index; trong lúc đó $search chưa ra kết quả và web tự dùng cách tìm thường.
     *
     * @return true khi nên thử $search
     */
    private boolean prepareSearch() {
        if (searchSupported && !searchIndexTried) {
            searchIndexTried = true;
            try {
                // Tạo index Atlas Search bằng code, không phải vào giao diện Atlas tạo tay.
                products().createSearchIndex(SEARCH_INDEX, SEARCH_DEFINITION);
            } catch (RuntimeException e) {
                // Index đã có, hoặc máy chủ không hỗ trợ: cả hai trường hợp đều đi tiếp
            }
        }
        return searchSupported;
    }

    /** Ghép điều kiện lọc. Pattern.quote để chữ người dùng gõ không bị hiểu là regex. */
    private Bson filter(String keyword, String category) {
        List<Bson> parts = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            parts.add(Filters.regex("name", Pattern.compile(Pattern.quote(keyword.trim()),
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE)));
        }
        if (category != null && !category.isBlank()) {
            // Có chọn danh mục thì category phải bằng đúng danh mục đó.
            parts.add(Filters.eq("category", category));
        }
        // Không có điều kiện nào: document rỗng {} = lấy tất cả.
        return parts.isEmpty() ? new Document() : Filters.and(parts);
    }

    /** Object Java thành document. details là document con nằm ngay trong sản phẩm. */
    private Document toDocument(Product p) {
        return new Document("name", p.getName())
                .append("category", p.getCategory())
                // Decimal128: kiểu số thập phân chính xác của MongoDB, hợp để lưu tiền.
                .append("price", new Decimal128(p.getPrice()))
                .append("image", p.getImage())
                // details: document con, mỗi cây một bộ trường riêng (không cần thêm cột như SQL).
                .append("details", new Document(p.getDetails()))
                // reviews: mảng đánh giá nằm luôn trong document cây (thay cho bảng Review + JOIN).
                .append("reviews", p.getReviews().stream().map(this::toDocument).toList())
                // Lưu sẵn số lượt và tổng sao để xem điểm trung bình không phải cộng lại cả mảng.
                .append("ratingCount", p.getRatingCount())
                .append("ratingSum", p.getRatingSum());
    }

    /** Đánh giá thành document con (nằm trong mảng reviews). */
    private Document toDocument(Review r) {
        return new Document("username", r.getUsername())
                .append("rating", r.getRating())
                .append("comment", r.getComment())
                .append("createdAt", Date.from(r.getCreatedAt()));
    }

    /** Document thành object Java. */
    private Product toProduct(Document d) {
        Product p = new Product(d.getObjectId("_id").toHexString(), d.getString("name"),
                d.getString("category"), decimal(d.get("price")), d.getString("image"));
        // Document cũ có thể chưa có details, vẫn đọc bình thường
        Document details = d.get("details", Document.class);
        if (details != null) {
            details.forEach((key, value) -> p.getDetails().put(key, String.valueOf(value)));
        }
        // Mảng reviews lưu theo thứ tự thêm vào; đảo lại để đánh giá mới nhất lên đầu
        List<Document> reviews = d.getList("reviews", Document.class, List.of());
        for (int i = reviews.size() - 1; i >= 0; i--) {
            Document r = reviews.get(i);
            Date at = r.getDate("createdAt");
            p.getReviews().add(new Review(r.getString("username"), r.getInteger("rating", 0),
                    r.getString("comment"), at == null ? null : at.toInstant()));
        }
        p.setRatingCount(d.getInteger("ratingCount", 0));
        p.setRatingSum(d.getInteger("ratingSum", 0));
        return p;
    }

    /** Đổi giá trị số đọc từ MongoDB (Decimal128, Double...) thành BigDecimal. */
    private static BigDecimal decimal(Object value) {
        if (value instanceof Decimal128 dec) {
            return dec.bigDecimalValue();
        }
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }
}

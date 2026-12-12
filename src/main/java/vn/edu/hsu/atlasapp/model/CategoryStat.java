package vn.edu.hsu.atlasapp.model;

import java.math.BigDecimal;

/**
 * Một dòng thống kê theo danh mục, là kết quả của Aggregation Pipeline.
 *
 * @author Nhóm 3
 */
public class CategoryStat {

    private final String category;
    private final long count;
    private final BigDecimal average;
    private final BigDecimal min;
    private final BigDecimal max;

    /**
     * @param category danh mục
     * @param count số sản phẩm
     * @param average giá trung bình
     * @param min giá thấp nhất
     * @param max giá cao nhất
     */
    public CategoryStat(String category, long count, BigDecimal average, BigDecimal min, BigDecimal max) {
        this.category = category;
        this.count = count;
        this.average = average;
        this.min = min;
        this.max = max;
    }

    public String getCategory() { return category; }

    public long getCount() { return count; }

    public BigDecimal getAverage() { return average; }

    public BigDecimal getMin() { return min; }

    public BigDecimal getMax() { return max; }
}

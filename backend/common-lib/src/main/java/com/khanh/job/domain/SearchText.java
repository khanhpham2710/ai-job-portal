package com.khanh.job.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import lombok.Getter;
import org.jspecify.annotations.Nullable;

/**
 * Cột search_text do DB tự điền (trigger set_search_text) bằng cách nối tất cả cột của bảng, trừ
 * các cột của BaseEntity. Hibernate chỉ đọc, không bao giờ ghi.
 *
 * <p>Gắn vào entity: {@code @Embedded private SearchText searchText;}
 *
 * <p>Dùng trong query (Querydsl): {@code company.searchText.value}
 */
@Getter
@Embeddable
public class SearchText implements Serializable {

    @Column(
            name = "search_text",
            columnDefinition = "text",
            insertable = false,
            updatable = false)
    private @Nullable String value;
}

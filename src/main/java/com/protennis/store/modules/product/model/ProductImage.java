package com.protennis.store.modules.product.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "product_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = "id")
public class ProductImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ссылка на файл (S3 / CDN / локально)
    @Column(nullable = false)
    private String url;

    // порядок отображения (0 = главное фото)
    private Integer sortOrder;

    // можно потом расширить (например thumbnail / gallery)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;
}
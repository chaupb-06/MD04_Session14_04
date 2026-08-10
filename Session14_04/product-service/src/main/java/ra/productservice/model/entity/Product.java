package ra.productservice.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "products")
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "product_id")
    private String id;
    @Column(name = "product_name", nullable = false, length = 200)
    private String productName;
    @Column(columnDefinition = "numeric(10,2) default 0.00")
    @Builder.Default
    private Double price = 0.00;
    private Integer stock;
}

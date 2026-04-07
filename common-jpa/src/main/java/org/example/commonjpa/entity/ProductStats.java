package org.example.commonjpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "product_stats", uniqueConstraints = {
@UniqueConstraint(columnNames = {"product_id", "time_date"})
})
public class ProductStats {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    @CreationTimestamp
    private LocalDate statDate;
    private Integer clicks;
    private Integer cartAdds;
    @CreationTimestamp
    private LocalDateTime created;
}

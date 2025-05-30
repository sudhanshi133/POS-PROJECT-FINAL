package com.increff.pos.pojo;

import lombok.Getter;
import lombok.Setter;
import javax.persistence.*;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "inventory", uniqueConstraints = @UniqueConstraint(columnNames = "productId"))
public class InventoryPojo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer inventoryId;
    @Column(nullable = false)
    private Integer productId;
    @Column( nullable=false)
    private Integer quantity;

}

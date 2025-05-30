package com.increff.pos.pojo;

import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Setter
@Getter
@Entity
//telling that this is a table in db
@Table(name = "clients",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"clientName"})}
)
//this is used to mark the table present in db
//this is used to map the table in db
//if this table was not written then it would have named the table clientPojo
public class ClientPojo extends AbstractVersionedPojo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer clientId;
    @Column(nullable = false)
    @NotBlank(message = "Client name must not be blank")
    @Size(max = 100, message = "Client name must be at most 100 characters")
    private String clientName;
}

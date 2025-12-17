package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "tipo")
public class Type implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "id_tipo")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_type;

    @Column(name = "nombre")
    private String name;

    @Column(name = "restriccion")
    private String restriction;

    public Type() {

    }

    public Type(int id_type) {
        this.id_type = id_type;
    }


}

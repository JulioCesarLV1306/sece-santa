package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "persona")
public class Contact implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "id_persona")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_contact;

    @ManyToOne
    @JoinColumn(name = "id_tipo")
    private Type type;

    @Column(name = "numero")
    private String number;


    @Column(name = "nombre")
    private String name;

    @Column(name = "dni")
    private String dni;

    @Column(name = "correo")
    private String email;

    @Column(name = "estado")
    private int state;

    @Transient
    private String ape_paterno;

    @Transient
    private String ape_materno;

    @Transient
    private String nombres;

    @Transient
    private String tmp_parte;

    @Transient
    private String tmp_tipo;

    @Transient
    private byte[] foto;

    @Transient
    private String c_persona;


    public Contact() {
    }

    public Contact(int id_contact) {
        this.id_contact = id_contact;
    }

    public Contact(Type type, String number, String name, int state) {
        this.type = type;
        this.number = number;
        this.name = name;
        this.state = state;
    }
}

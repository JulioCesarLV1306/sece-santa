package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.util.List;

@Entity
@Data
@Table(name = "estadistica")
public class Estadistica implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "id_estadistica")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_estadistica;

    @ManyToOne
    @JoinColumn(name = "id_persona")
    private Contact contact;

    @Column(name = "consulta")
    private int consulta;

    @Column(name = "penal")
    private int penal;

    @Column(name = "laboral")
    private int laboral;

    @Column(name = "civil")
    private int civil;

    @Column(name = "familia")
    private int familia;

    @Column(name = "acta")
    private int acta;

    @Column(name = "resolucion")
    private int resolucion;

    @Column(name = "digitalizado")
    private int digitalizado;

    @Column(name = "deposito")
    private int deposito;

    @Column(name = "descarga")
    private int descarga;

    @Column(name = "email")
    private int email;

    @Column(name = "hojas")
    private int hojas;

    @Column(name = "fecha")
    private Date fecha;

    @Transient
    private List<Integer> totales;

    @Transient
    private int c_fuera;

    @Transient
    private String fecha_1;


}

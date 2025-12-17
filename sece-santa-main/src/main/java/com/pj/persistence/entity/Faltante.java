package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;

@Entity
@Data
@Table(name = "faltante")
public class Faltante implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Basic(optional = false)
    @Column(name = "id_faltante")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_faltante;

    @ManyToOne
    @JoinColumn(name = "id_persona")
    private Contact contact;

    @Column(name = "fecha_solicitada")
    private Date fecha_solicitada;

    @Column(name = "hora_solicitada")
    private Time hora_solicitada;

    @Column(name = "fecha_subsanacion")
    private Date fecha_subsanacion;

    @Column(name = "fecha_acta")
    private Date fecha_acta;

    @Column(name = "expediente")
    private String expediente;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "estado")
    private int estado;


}

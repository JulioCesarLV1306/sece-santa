package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Data
@Table(name = "acta_aux")
public class Acta_Aux implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_acta")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_acta;

    @Column(name = "n_unico")
    private String n_unico;

    @Column(name = "n_incidente")
    private int n_incidente;

    @Column(name = "id_persona")
    private int id_persona;

    @Column(name = "row_number")
    private int row_number;

    @Column(name = "fecha")
    private Date fecha;

    @Column(name = "activo")
    private String activo;

    @Column(name = "n_audiencia")
    private String n_audiencia;

    @Column(name = "x_desc_audiencia")
    private String x_desc_audiencia;

    @Column(name = "f_creacion")
    private Timestamp f_creacion;

    @Column(name = "is_selected")
    private String is_selected;

    public Acta_Aux() {

    }

    public Acta_Aux(String n_unico, int n_incidente, int id_persona, int row_number, String n_audiencia, String x_desc_audiencia, Timestamp f_creacion) {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        this.n_unico = n_unico;
        this.n_incidente = n_incidente;
        this.id_persona = id_persona;
        this.row_number = row_number;
        this.n_audiencia = n_audiencia;
        this.x_desc_audiencia = x_desc_audiencia;
        this.f_creacion = f_creacion;
        this.activo = "S";
        this.is_selected = "N";
        this.fecha = sqlDate;
    }
}

package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Data
@Table(name = "resolucion_aux")
public class Resolucion_Aux implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_resolucion")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_resolucion;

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

    @Column(name = "x_resolucion")
    private String x_resolucion;

    @Column(name = "sumilla")
    private String sumilla;

    @Column(name = "f_creacion")
    private Timestamp f_creacion;

    @Column(name = "is_selected")
    private String is_selected;

    public Resolucion_Aux() {
    }

    public Resolucion_Aux(String n_unico, int n_incidente, int id_persona, int row_number, String x_resolucion, Timestamp f_creacion, String sumilla) {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        this.n_unico = n_unico;
        this.n_incidente = n_incidente;
        this.id_persona = id_persona;
        this.row_number = row_number;
        this.f_creacion = f_creacion;
        this.x_resolucion = x_resolucion;
        this.sumilla = sumilla;
        this.activo = "S";
        this.is_selected = "N";
        this.fecha = sqlDate;
    }

}

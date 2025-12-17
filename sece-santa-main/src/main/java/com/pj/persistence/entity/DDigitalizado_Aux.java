package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Timestamp;

@Entity
@Data
@Table(name = "dd_aux")
public class DDigitalizado_Aux implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_dd")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_dd;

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

    @Column(name = "fecha_asociacion")
    private Timestamp fecha_asociacion;

    @Column(name = "sumilla")
    private String sumilla;

    @Column(name = "is_selected")
    private String is_selected;

    public DDigitalizado_Aux() {
    }


    public DDigitalizado_Aux(String n_unico, int n_incidente, int id_persona, int row_number, Timestamp fecha_asociacion, String sumilla) {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        this.n_unico = n_unico;
        this.n_incidente = n_incidente;
        this.id_persona = id_persona;
        this.row_number = row_number;
        this.fecha_asociacion = fecha_asociacion;
        this.sumilla = sumilla;
        this.activo = "S";
        this.is_selected = "N";
        this.fecha = sqlDate;
    }
}

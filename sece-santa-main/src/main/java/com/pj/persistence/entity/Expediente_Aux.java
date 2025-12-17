package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;

@Entity
@Data
@Table(name = "expediente_aux")
public class Expediente_Aux implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_expediente")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_expediente;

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

    @Column(name = "number_file")
    private String number_file;

    @Column(name = "sumilla")
    private String sumilla;

    @Column(name = "organo")
    private String organo;

    @Column(name = "activo")
    private String activo;

    @Column(name = "is_selected")
    private String is_selected;

    public Expediente_Aux() {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        this.activo = "S";
        this.is_selected = "N";
        this.fecha = sqlDate;
    }

    public Expediente_Aux(String n_unico, int n_incidente, int id_persona, int row_number, String number_file, String sumilla, String organo, String is_selected) {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        this.n_unico = n_unico;
        this.n_incidente = n_incidente;
        this.id_persona = id_persona;
        this.row_number = row_number;
        this.number_file = number_file;
        this.sumilla = sumilla;
        this.organo = organo;
        this.activo = "S";
        this.is_selected = is_selected;
        this.fecha = sqlDate;
    }
}

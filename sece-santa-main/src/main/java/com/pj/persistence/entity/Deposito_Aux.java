package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;

@Entity
@Data
@Table(name = "deposito_aux")
public class Deposito_Aux implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_deposito")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_deposito;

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

    @Column(name = "is_selected")
    private String is_selected;

    @Column(name = "ndeposito")
    private String ndeposito;

    @Column(name = "depositante")
    private String depositante;

    @Column(name = "moneda")
    private String moneda;

    @Column(name = "monto")
    private float monto;

    @Column(name = "estado")
    private String estado;


    public Deposito_Aux() {
    }

    public Deposito_Aux(String n_unico, int n_incidente, int id_persona, int row_number, String ndeposito, String depositante, String moneda, float monto, String estado) {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        this.n_unico = n_unico;
        this.n_incidente = n_incidente;
        this.id_persona = id_persona;
        this.row_number = row_number;
        this.activo = "S";
        this.is_selected = "N";
        this.fecha = sqlDate;
        this.ndeposito = ndeposito;
        this.depositante = depositante;
        this.moneda = moneda;
        this.monto = monto;
        this.estado = estado;
    }
}

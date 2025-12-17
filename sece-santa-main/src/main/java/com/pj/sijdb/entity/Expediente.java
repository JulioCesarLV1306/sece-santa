package com.pj.sijdb.entity;

import lombok.Data;

import java.sql.Date;
import java.util.List;

@Data
public class Expediente {

    private String unico;

    private String incidente;

    private String numero_expediente;

    private String sumilla;

    private String delito;

    private String articulo;

    private String organo;

    private List<Persona> implicados;

    private Date fecha;

    // Para Consulta
    private String tmp_parte;
    private String nombre_parte;
    private String ubicacion;


}

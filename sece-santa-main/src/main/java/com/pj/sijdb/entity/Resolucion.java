package com.pj.sijdb.entity;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class Resolucion {

    private String sumilla;

    private String nro_resolucion;

    private Timestamp fecha_creacion;

}

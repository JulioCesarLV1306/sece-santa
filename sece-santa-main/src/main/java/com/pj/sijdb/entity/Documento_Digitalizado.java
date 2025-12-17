package com.pj.sijdb.entity;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class Documento_Digitalizado {

    private Timestamp fecha_asociacion;

    private String sumilla;


}

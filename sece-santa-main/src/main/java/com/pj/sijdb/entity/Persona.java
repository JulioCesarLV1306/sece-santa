package com.pj.sijdb.entity;

import lombok.Data;

import java.util.List;

@Data
public class Persona {


    private String ape_paterno;

    private String ape_materno;

    private String nombres;

    private String tmp_parte;

    private String tmp_tipo;

    private byte[] foto;

    private String c_persona;

    private List<Firma> firmas;


}

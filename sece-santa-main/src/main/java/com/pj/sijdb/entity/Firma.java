package com.pj.sijdb.entity;

import lombok.Data;

import java.sql.Timestamp;

@Data
public class Firma {

	private Timestamp fecha_programada;
	
	private Timestamp firma;
	
	private String estado;
	
	private String observacion;


	
}

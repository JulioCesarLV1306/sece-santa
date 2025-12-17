package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Data
@Table(name = "estado")
public class Estado implements Serializable{

	private static final long serialVersionUID = 1L;
	
	@Id
	@Basic(optional = false)
	@Column(name = "id_estado")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id_estado;
	
	@Column(name = "descripcion")
	private String descripcion;


	public Estado(int id_estado) {
		this.id_estado = id_estado;
	}

	public Estado() {

	}


	
	
	
}

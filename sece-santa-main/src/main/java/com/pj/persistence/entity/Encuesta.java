package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;

@Entity
@Data
@Table(name = "Encuesta")
public class Encuesta implements Serializable {

	private static final long serialVersionUID = 1L;

	@Id
	@Basic(optional = false)
	@Column(name = "id_encuesta")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int id_encuesta;

	@ManyToOne
	@JoinColumn(name = "id_persona")
	private Contact contact;

	@Column(name = "respuesta")
	private int respuesta;

	@Column(name = "fecha")
	private Date fecha;

	@Column(name = "hora")
	private Time hora;


}

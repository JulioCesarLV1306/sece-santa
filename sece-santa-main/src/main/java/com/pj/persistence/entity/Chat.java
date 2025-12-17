package com.pj.persistence.entity;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.sql.Date;
import java.sql.Time;

@Entity
@Data
@Table(name = "chat")
public class Chat implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id_chat")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id_chat;

    @ManyToOne
    @JoinColumn(name = "id_persona")
    private Contact contact;

    @ManyToOne
    @JoinColumn(name = "id_estado")
    private Estado estado;

    @Column(name = "id_chat_telegram")
    private String id_chat_telegram;

    @Column(name = "mensaje")
    private String mensaje;

    @Column(name = "fecha")
    private Date fecha;

    @Column(name = "hora")
    private Time hora;

    @Transient
    private boolean first_message;

    public Chat() {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        Time sqlTime = new Time(date.getTime());
        this.fecha = sqlDate;
        this.hora = sqlTime;
    }

    public Chat(Contact contact, Estado estado, String id_chat_telegram, String mensaje) {
        java.util.Date date = new java.util.Date();
        Date sqlDate = new Date(date.getTime());
        Time sqlTime = new Time(date.getTime());
        this.contact = contact;
        this.estado = estado;
        this.id_chat_telegram = id_chat_telegram;
        this.mensaje = mensaje;
        this.fecha = sqlDate;
        this.hora = sqlTime;
    }
}

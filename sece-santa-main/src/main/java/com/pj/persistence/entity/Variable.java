    package com.pj.persistence.entity;

    import lombok.Data;

    import javax.persistence.*;
    import java.io.Serializable;

    @Entity
    @Data
    @Table(name = "variable")
    public class Variable implements Serializable {

        private static final long serialVersionUID = 1L;

        @Id
        @Column(name = "id_variable")
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private int id_chat;

        @Column(name = "variable_name")
        private String variable_name;

        @Column(name = "variable_value")
        private String variable_value;
    }

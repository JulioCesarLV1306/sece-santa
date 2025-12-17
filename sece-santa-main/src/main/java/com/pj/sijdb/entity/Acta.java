    package com.pj.sijdb.entity;

    import lombok.Data;

    import java.sql.Timestamp;

    @Data
    public class Acta {

        private String naudiencia;

        private String des_audiencia;

        private Timestamp fecha_creacion;

        private String resolucion;


    }

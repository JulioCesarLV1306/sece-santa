package com.pj.persistence.service;


import com.pj.persistence.entity.Estado;

public interface IEstadoService {
    Estado findTopById_estadoIn(String estado1, String estado2, String id_chat_telegram);

    Estado lastStatus(String id_chat_telegram);
}

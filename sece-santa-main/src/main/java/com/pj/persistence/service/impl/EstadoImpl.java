package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Estado;
import com.pj.persistence.repository.IEstadoRepository;
import com.pj.persistence.service.IEstadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadoImpl implements IEstadoService {

    @Autowired
    private IEstadoRepository repository;


    @Override
    public Estado findTopById_estadoIn(String estado1, String estado2, String id_chat_telegram) {
        Estado estado = new Estado();
        try {
            estado = repository.findTopById_estadoIn(estado1, estado2, id_chat_telegram);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (estado == null) {
                estado = new Estado();
            }
        }
        return estado;
    }

    @Override
    public Estado lastStatus(String id_chat_telegram) {
        Estado estado = new Estado();
        try {
            estado = repository.lastStatus(id_chat_telegram);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (estado == null) {
                estado = new Estado();
            }
        }
        return estado;
    }
}

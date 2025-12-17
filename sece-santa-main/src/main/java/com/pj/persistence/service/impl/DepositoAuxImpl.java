package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Deposito_Aux;
import com.pj.persistence.repository.IDepositoAuxRepository;
import com.pj.persistence.service.IDepositoAuxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DepositoAuxImpl implements IDepositoAuxService {

    @Autowired
    private IDepositoAuxRepository repository;


    @Override
    public boolean save(Deposito_Aux depositoAux) {
        boolean flag = false;
        try {
            depositoAux = prepareSave(depositoAux);
            depositoAux = repository.save(depositoAux);
            flag = (depositoAux.getId_deposito() != 0) ? true : false;
        } catch (Exception e) {
            System.out.println(e);
        }
        return flag;

    }

    @Override
    public List<Deposito_Aux> getSearch(int id_persona) {
        List<Deposito_Aux> list = new ArrayList<>();
        try {
            list = repository.getSearch(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (list == null) {
                list = new ArrayList<>();
            }
        }
        return list;
    }

    @Override
    public void disableOldSearch(int id_persona) {
        try {
            repository.disableOldSearch(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        }
    }


    private Deposito_Aux prepareSave(Deposito_Aux depositoAux) {
        java.util.Date date = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        depositoAux.setFecha(sqlDate);
        return depositoAux;
    }
}

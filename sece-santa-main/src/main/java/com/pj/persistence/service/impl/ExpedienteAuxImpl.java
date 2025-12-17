package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Expediente_Aux;
import com.pj.persistence.repository.IExpedienteAuxRepository;
import com.pj.persistence.service.IExpedienteAuxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ExpedienteAuxImpl implements IExpedienteAuxService {

    @Autowired
    private IExpedienteAuxRepository repository;

    @Override
    public boolean save(Expediente_Aux expediente_aux) {
        boolean flag = false;
        try {
            expediente_aux = prepareSave(expediente_aux);
            expediente_aux = repository.save(expediente_aux);
            flag = (expediente_aux.getId_expediente() > 0) ? true : false;
        } catch (Exception e) {
            System.out.println(e);
        }
        return flag;
    }

    @Override
    public void disableOldSearch(int id_persona) {
        try {
            repository.disableOldSearch(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Override
    public int getMaxRow(int id_persona) {
        int max_row = 0;
        try {
            max_row = repository.getMaxRow(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        }
        return max_row;
    }

    @Override
    public List<Expediente_Aux> getSearch(int id_persona) {
        List<Expediente_Aux> list = new ArrayList<>();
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
    public void updateSelectedRow(int id_persona, int row_number) {
        try {
            repository.updateSelectedRow(id_persona, row_number);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Override
    public Expediente_Aux getSelectedFile(int id_persona) {
        Expediente_Aux exp = null;
        try {
            exp = repository.getSelectedFile(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (exp == null) {
                exp = new Expediente_Aux();
            }
        }
        return exp;
    }


    private Expediente_Aux prepareSave(Expediente_Aux expediente_aux) {
        java.util.Date date = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        expediente_aux.setFecha(sqlDate);
        return expediente_aux;
    }
}

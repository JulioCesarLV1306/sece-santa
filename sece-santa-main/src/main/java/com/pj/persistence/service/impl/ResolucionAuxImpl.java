package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Resolucion_Aux;
import com.pj.persistence.repository.IResolucionAuxRepository;
import com.pj.persistence.service.IResolucionAuxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ResolucionAuxImpl implements IResolucionAuxService {

    @Autowired
    private IResolucionAuxRepository repository;

    @Override
    public boolean save(Resolucion_Aux resolucion_aux) {
        boolean flag = false;
        try {
            resolucion_aux = prepareSave(resolucion_aux);
            resolucion_aux = repository.save(resolucion_aux);
            flag = (resolucion_aux.getId_resolucion() > 0) ? true : false;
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
    public List<Resolucion_Aux> getSearch(int id_persona) {
        List<Resolucion_Aux> list = new ArrayList<>();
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
    public void updateSelectedRow(int id_persona, int row_number) {
        try {
            repository.updateSelectedRow(id_persona, row_number);
        } catch (Exception e) {
            System.out.println(e);
        }
    }

    @Override
    public Resolucion_Aux getSelectedFile(int id_persona) {
        Resolucion_Aux resolucion_aux = null;
        try {
            resolucion_aux = repository.getSelectedFile(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (resolucion_aux == null) {
                resolucion_aux = new Resolucion_Aux();
            }
        }
        return resolucion_aux;
    }


    private Resolucion_Aux prepareSave(Resolucion_Aux resolucion_aux) {
        java.util.Date date = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        resolucion_aux.setFecha(sqlDate);
        resolucion_aux.setSumilla((resolucion_aux.getSumilla().length() > 699) ? resolucion_aux.getSumilla().substring(0, 699) : resolucion_aux.getSumilla());
        return resolucion_aux;
    }
}

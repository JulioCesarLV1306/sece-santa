package com.pj.persistence.service.impl;

import com.pj.persistence.entity.DDigitalizado_Aux;
import com.pj.persistence.repository.IDDigitalizadoAuxRepository;
import com.pj.persistence.service.IDDigitalizadoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class DDigitalizadoImpl implements IDDigitalizadoService {

    @Autowired
    private IDDigitalizadoAuxRepository repository;

    @Override
    public boolean save(DDigitalizado_Aux dDigitalizado_aux) {
        boolean flag = false;
        try {
            dDigitalizado_aux = prepareSave(dDigitalizado_aux);
            dDigitalizado_aux = repository.save(dDigitalizado_aux);
            flag = (dDigitalizado_aux.getId_dd() > 0) ? true : false;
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
    public List<DDigitalizado_Aux> getSearch(int id_persona) {
        List<DDigitalizado_Aux> list = new ArrayList<>();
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
    public DDigitalizado_Aux getSelectedFile(int id_persona) {
        DDigitalizado_Aux dDigitalizado_aux = null;
        try {
            dDigitalizado_aux = repository.getSelectedFile(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (dDigitalizado_aux == null) {
                dDigitalizado_aux = new DDigitalizado_Aux();
            }
        }
        return dDigitalizado_aux;
    }

    private DDigitalizado_Aux prepareSave(DDigitalizado_Aux dDigitalizado_aux) {
        java.util.Date date = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        dDigitalizado_aux.setFecha(sqlDate);
        dDigitalizado_aux.setSumilla((dDigitalizado_aux.getSumilla().length() > 699) ? dDigitalizado_aux.getSumilla().substring(0, 699) : dDigitalizado_aux.getSumilla());
        return dDigitalizado_aux;
    }


}

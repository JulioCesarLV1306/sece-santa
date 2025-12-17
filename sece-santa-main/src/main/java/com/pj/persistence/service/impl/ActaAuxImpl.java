package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Acta_Aux;
import com.pj.persistence.repository.IActaAuxRepository;
import com.pj.persistence.service.IActaAuxService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ActaAuxImpl implements IActaAuxService {

    @Autowired
    private IActaAuxRepository repository;

    @Override
    public boolean save(Acta_Aux acta_aux) {
        boolean flag = false;
        try {
            acta_aux = prepareSave(acta_aux);
            acta_aux = repository.save(acta_aux);
            flag = (acta_aux.getId_acta() > 0) ? true : false;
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
    public List<Acta_Aux> getSearch(int id_persona) {
        List<Acta_Aux> list = new ArrayList<>();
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
    public Acta_Aux getSelectedFile(int id_persona) {
        Acta_Aux acta = null;
        try {
            acta = repository.getSelectedFile(id_persona);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (acta == null) {
                acta = new Acta_Aux();
            }
        }
        return acta;
    }

    private Acta_Aux prepareSave(Acta_Aux acta_aux) {
        java.util.Date date = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        acta_aux.setFecha(sqlDate);
        acta_aux.setX_desc_audiencia((acta_aux.getX_desc_audiencia().length() > 699) ? acta_aux.getX_desc_audiencia().substring(0, 699) : acta_aux.getX_desc_audiencia());
        return acta_aux;
    }


}

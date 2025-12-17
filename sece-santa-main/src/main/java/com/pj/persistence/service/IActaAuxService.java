package com.pj.persistence.service;

import com.pj.persistence.entity.Acta_Aux;

import java.util.List;

public interface IActaAuxService {

    boolean save(Acta_Aux acta_aux);

    void disableOldSearch(int id_persona);

    List<Acta_Aux> getSearch(int id_persona);

    int getMaxRow(int id_persona);

    void updateSelectedRow(int id_persona, int row_number);

    Acta_Aux getSelectedFile(int id_persona);
}

package com.pj.persistence.service;

import com.pj.persistence.entity.Expediente_Aux;

import java.util.List;

public interface IExpedienteAuxService {

    boolean save(Expediente_Aux expediente_aux);

    void disableOldSearch(int id_persona);

    int getMaxRow(int id_persona);

    List<Expediente_Aux> getSearch(int id_persona);

    void updateSelectedRow(int id_persona, int row_number);

    Expediente_Aux getSelectedFile(int id_persona);
}

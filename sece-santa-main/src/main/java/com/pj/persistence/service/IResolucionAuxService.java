package com.pj.persistence.service;

import com.pj.persistence.entity.Resolucion_Aux;

import java.util.List;

public interface IResolucionAuxService {


    boolean save(Resolucion_Aux resolucion_aux);

    void disableOldSearch(int id_persona);

    List<Resolucion_Aux> getSearch(int id_persona);

    int getMaxRow(int id_persona);

    void updateSelectedRow(int id_persona, int row_number);

    Resolucion_Aux getSelectedFile(int id_persona);
}

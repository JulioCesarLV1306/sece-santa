package com.pj.persistence.service;

import com.pj.persistence.entity.DDigitalizado_Aux;

import java.util.List;

public interface IDDigitalizadoService {

    boolean save(DDigitalizado_Aux dDigitalizado_aux);

    void disableOldSearch(int id_persona);

    List<DDigitalizado_Aux> getSearch(int id_persona);

    int getMaxRow(int id_persona);

    void updateSelectedRow(int id_persona, int row_number);

    DDigitalizado_Aux getSelectedFile(int id_persona);
}

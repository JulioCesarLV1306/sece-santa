package com.pj.persistence.service;

import com.pj.persistence.entity.Deposito_Aux;

import java.util.List;

public interface IDepositoAuxService {

    boolean save(Deposito_Aux depositoAux);

    List<Deposito_Aux> getSearch(int id_persona);

    void disableOldSearch(int id_persona);
}

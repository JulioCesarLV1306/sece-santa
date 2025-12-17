package com.pj.persistence.service;

import com.pj.enums.EEstadisticaOptions;
import com.pj.persistence.entity.Contact;

public interface IEstadisticaService {

    void update(Contact contact, EEstadisticaOptions eEstadisticaOptions, int increment);

}

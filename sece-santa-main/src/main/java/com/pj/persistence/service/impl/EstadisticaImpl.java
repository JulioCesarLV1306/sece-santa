package com.pj.persistence.service.impl;

import com.pj.enums.EEstadisticaOptions;
import com.pj.persistence.entity.Contact;
import com.pj.persistence.entity.Estadistica;
import com.pj.persistence.repository.IEstadisticaRepository;
import com.pj.persistence.service.IEstadisticaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class EstadisticaImpl implements IEstadisticaService {

    @Autowired
    private IEstadisticaRepository repository;

    @Override
    public void update(Contact contact, EEstadisticaOptions eEstadisticaOptions, int increment) {
        try {
            Estadistica estadistica = repository.getByContact(contact.getId_contact());
            if (estadistica == null) {
                estadistica = new Estadistica();
                estadistica.setContact(contact);
                java.util.Date date = new java.util.Date();
                java.sql.Date sqlDate = new java.sql.Date(date.getTime());
                estadistica.setFecha(sqlDate);
            }
            switch (eEstadisticaOptions) {
                case consulta:
                    estadistica.setConsulta(estadistica.getConsulta() + increment);
                    break;
                case penal:
                    estadistica.setPenal(estadistica.getPenal() + increment);
                    break;
                case laboral:
                    estadistica.setLaboral(estadistica.getLaboral() + increment);
                    break;
                case civil:
                    estadistica.setCivil(estadistica.getCivil() + increment);
                    break;
                case familia:
                    estadistica.setFamilia(estadistica.getFamilia() + increment);
                    break;
                case acta:
                    estadistica.setActa(estadistica.getActa() + increment);
                    break;
                case resolucion:
                    estadistica.setResolucion(estadistica.getResolucion() + increment);
                    break;
                case digitalizado:
                    estadistica.setDigitalizado(estadistica.getDigitalizado() + increment);
                    break;
                case deposito:
                    estadistica.setDeposito(estadistica.getDeposito() + increment);
                    break;
                case chat:
                    estadistica.setDescarga(estadistica.getDescarga() + increment);
                    break;
                case email:
                    estadistica.setEmail(estadistica.getEmail() + increment);
                    break;
                case papel:
                    estadistica.setHojas(estadistica.getHojas() + increment);
                    break;

            }
            repository.save(estadistica);
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}

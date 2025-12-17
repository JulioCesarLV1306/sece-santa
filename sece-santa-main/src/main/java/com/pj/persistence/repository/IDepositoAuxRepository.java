package com.pj.persistence.repository;


import com.pj.persistence.entity.Deposito_Aux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IDepositoAuxRepository extends JpaRepository<Deposito_Aux, Integer> {

    @Transactional
    @Modifying
    @Query("UPDATE Deposito_Aux deaux  " +
            "SET deaux.activo = 'N' " +
            "WHERE deaux.id_persona = :id_persona AND deaux.fecha = current_date ")
    void disableOldSearch(@Param("id_persona") int id_persona);


    @Query("SELECT deaux " +
            "FROM Deposito_Aux  deaux " +
            "WHERE deaux.id_persona = :id_persona AND deaux.fecha = current_date  AND deaux.activo = 'S' " +
            "ORDER BY deaux.row_number asc")
    List<Deposito_Aux> getSearch(@Param("id_persona") int id_persona);
}

package com.pj.persistence.repository;

import com.pj.persistence.entity.Expediente_Aux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IExpedienteAuxRepository extends JpaRepository<Expediente_Aux, Integer> {
    @Transactional
    @Modifying
    @Query("UPDATE Expediente_Aux eaux  " +
            "SET eaux.activo = 'N' " +
            "WHERE eaux.id_persona = :id_persona AND eaux.fecha = current_date ")
    void disableOldSearch(@Param("id_persona") int id_persona);

    @Query("SELECT MAX(eaux.row_number) " +
            "FROM Expediente_Aux eaux " +
            "WHERE eaux.id_persona = :id_persona AND eaux.fecha = current_date AND eaux.activo = 'S'")
    int getMaxRow(@Param("id_persona") int id_persona);

    @Query("SELECT eaux " +
            "FROM Expediente_Aux  eaux " +
            "WHERE eaux.id_persona = :id_persona AND eaux.fecha = current_date  AND eaux.activo = 'S' " +
            "ORDER BY eaux.row_number asc")
    List<Expediente_Aux> getSearch(@Param("id_persona") int id_persona);

    @Transactional
    @Modifying
    @Query("UPDATE Expediente_Aux  eaux " +
            "SET eaux.is_selected = 'S' " +
            "WHERE eaux.id_persona = :id_persona AND eaux.row_number = :row_number AND eaux.fecha = current_date  AND eaux.activo = 'S' ")
    void updateSelectedRow(@Param("id_persona") int id_persona, @Param("row_number") int row_number);


    @Query(value = "SELECT eaux " +
            "FROM Expediente_Aux eaux " +
            "WHERE eaux.id_persona = :id_persona AND eaux.is_selected = 'S' AND eaux.activo = 'S' AND eaux.fecha = current_date ")
    Expediente_Aux getSelectedFile(@Param("id_persona") int id_persona);
}

package com.pj.persistence.repository;

import com.pj.persistence.entity.DDigitalizado_Aux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IDDigitalizadoAuxRepository extends JpaRepository<DDigitalizado_Aux, Integer> {


    @Transactional
    @Modifying
    @Query("UPDATE DDigitalizado_Aux daux  " +
            "SET daux.activo = 'N' " +
            "WHERE daux.id_persona = :id_persona AND daux.fecha = current_date ")
    void disableOldSearch(@Param("id_persona") int id_persona);


    @Query("SELECT daux " +
            "FROM DDigitalizado_Aux  daux " +
            "WHERE daux.id_persona = :id_persona AND daux.fecha = current_date  AND daux.activo = 'S' " +
            "ORDER BY daux.row_number asc")
    List<DDigitalizado_Aux> getSearch(@Param("id_persona") int id_persona);


    @Query("SELECT MAX(daux.row_number) " +
            "FROM DDigitalizado_Aux daux " +
            "WHERE daux.id_persona = :id_persona AND daux.fecha = current_date AND daux.activo = 'S'")
    int getMaxRow(@Param("id_persona") int id_persona);

    @Transactional
    @Modifying
    @Query("UPDATE DDigitalizado_Aux  daux " +
            "SET daux.is_selected = 'S' " +
            "WHERE daux.id_persona = :id_persona AND daux.row_number = :row_number AND daux.fecha = current_date  AND daux.activo = 'S' ")
    void updateSelectedRow(@Param("id_persona") int id_persona, @Param("row_number") int row_number);

    @Query(value = "SELECT daux " +
            "FROM DDigitalizado_Aux daux " +
            "WHERE daux.id_persona = :id_persona AND daux.is_selected = 'S' AND daux.activo = 'S' AND daux.fecha = current_date ")
    DDigitalizado_Aux getSelectedFile(@Param("id_persona") int id_persona);


}

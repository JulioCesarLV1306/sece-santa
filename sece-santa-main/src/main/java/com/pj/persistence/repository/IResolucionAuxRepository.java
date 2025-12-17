package com.pj.persistence.repository;

import com.pj.persistence.entity.Resolucion_Aux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IResolucionAuxRepository extends JpaRepository<Resolucion_Aux, Integer> {

    @Transactional
    @Modifying
    @Query("UPDATE Resolucion_Aux rux  " +
            "SET rux.activo = 'N' " +
            "WHERE rux.id_persona = :id_persona AND rux.fecha = current_date ")
    void disableOldSearch(@Param("id_persona") int id_persona);


    @Query("SELECT rux " +
            "FROM Resolucion_Aux  rux " +
            "WHERE rux.id_persona = :id_persona AND rux.fecha = current_date  AND rux.activo = 'S' " +
            "ORDER BY rux.row_number asc")
    List<Resolucion_Aux> getSearch(@Param("id_persona") int id_persona);

    @Query("SELECT MAX(rux.row_number) " +
            "FROM Resolucion_Aux rux " +
            "WHERE rux.id_persona = :id_persona AND rux.fecha = current_date AND rux.activo = 'S'")
    int getMaxRow(@Param("id_persona") int id_persona);


    @Transactional
    @Modifying
    @Query("UPDATE Resolucion_Aux  rux " +
            "SET rux.is_selected = 'S' " +
            "WHERE rux.id_persona = :id_persona AND rux.row_number = :row_number AND rux.fecha = current_date  AND rux.activo = 'S' ")
    void updateSelectedRow(@Param("id_persona") int id_persona, @Param("row_number") int row_number);


    @Query(value = "SELECT rux " +
            "FROM Resolucion_Aux rux " +
            "WHERE rux.id_persona = :id_persona AND rux.is_selected = 'S' AND rux.activo = 'S' AND rux.fecha = current_date ")
    Resolucion_Aux getSelectedFile(@Param("id_persona") int id_persona);
}

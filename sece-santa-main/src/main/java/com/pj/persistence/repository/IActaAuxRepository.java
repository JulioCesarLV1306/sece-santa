package com.pj.persistence.repository;

import com.pj.persistence.entity.Acta_Aux;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface IActaAuxRepository extends JpaRepository<Acta_Aux, Integer> {


    @Transactional
    @Modifying
    @Query("UPDATE Acta_Aux aux  " +
            "SET aux.activo = 'N' " +
            "WHERE aux.id_persona = :id_persona AND aux.fecha = current_date ")
    void disableOldSearch(@Param("id_persona") int id_persona);


    @Query("SELECT aux " +
            "FROM Acta_Aux  aux " +
            "WHERE aux.id_persona = :id_persona AND aux.fecha = current_date  AND aux.activo = 'S' " +
            "ORDER BY aux.row_number asc")
    List<Acta_Aux> getSearch(@Param("id_persona") int id_persona);


    @Query("SELECT MAX(aux.row_number) " +
            "FROM Acta_Aux aux " +
            "WHERE aux.id_persona = :id_persona AND aux.fecha = current_date AND aux.activo = 'S'")
    int getMaxRow(@Param("id_persona") int id_persona);

    @Transactional
    @Modifying
    @Query("UPDATE Acta_Aux  aux " +
            "SET aux.is_selected = 'S' " +
            "WHERE aux.id_persona = :id_persona AND aux.row_number = :row_number AND aux.fecha = current_date  AND aux.activo = 'S' ")
    void updateSelectedRow(@Param("id_persona") int id_persona, @Param("row_number") int row_number);

    @Query(value = "SELECT aux " +
            "FROM Acta_Aux aux " +
            "WHERE aux.id_persona = :id_persona AND aux.is_selected = 'S' AND aux.activo = 'S' AND aux.fecha = current_date ")
    Acta_Aux getSelectedFile(@Param("id_persona") int id_persona);

}




package com.pj.persistence.repository;


import com.pj.persistence.entity.Estadistica;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IEstadisticaRepository extends JpaRepository<Estadistica, Integer> {

    @Query("SELECT e " +
            "FROM Estadistica  e " +
            "WHERE e.contact.id_contact = :contactId AND e.fecha = current_date ")
    Estadistica getByContact(@Param("contactId") int contactId);

}

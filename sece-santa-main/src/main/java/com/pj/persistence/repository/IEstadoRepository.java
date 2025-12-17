    package com.pj.persistence.repository;

    import com.pj.persistence.entity.Estado;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;

    @Repository
    public interface IEstadoRepository extends JpaRepository<Estado, Integer> {

        @Query(value = "SELECT e.id_estado, e.descripcion " +
                "FROM Chat c " +
                "INNER JOIN Estado e ON e.id_estado = c.id_estado " +
                "WHERE c.id_estado IN (:estado1,:estado2) " +
                "AND c.id_chat_telegram = :id_chat_telegram " +
                "ORDER BY c.id_chat desc LIMIT 1 ", nativeQuery = true)
        Estado findTopById_estadoIn(@Param("estado1") String estado1, @Param("estado2") String estado2, @Param("id_chat_telegram") String id_chat_telegram);


        @Query(value = "SELECT e.id_estado, e.descripcion " +
                "FROM Chat c " +
                "INNER JOIN Estado e ON e.id_estado = c.id_estado " +
                "WHERE c.id_chat_telegram = :id_chat_telegram " +
                "ORDER BY c.id_chat desc LIMIT 1", nativeQuery = true)
        Estado lastStatus(@Param("id_chat_telegram") String id_chat_telegram);



    }

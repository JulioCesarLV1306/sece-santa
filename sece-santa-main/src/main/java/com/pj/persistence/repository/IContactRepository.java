package com.pj.persistence.repository;

import com.pj.persistence.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface IContactRepository extends JpaRepository<Contact, Integer> {

    Contact findByNumber(String number);

    @Query(value = "SELECT p.id_persona, p.id_tipo, p.numero, p.nombre, p.dni, p.correo, p.estado " +
            "FROM Chat c  " +
            "INNER JOIN Persona p ON p.id_persona = c.id_persona " +
            "WHERE c.id_chat_telegram = :id_chat_telegram AND p.id_persona <> 1 LIMIT 1", nativeQuery = true)
    Contact findByChatId(String id_chat_telegram);

    @Query(value = "SELECT p.nombre " +
            "FROM Persona p " +
            "INNER JOIN Chat c ON c.id_persona = p.id_persona AND c.id_chat_telegram = :id_chat_telegram " +
            "WHERE p.id_tipo  <> 9  AND p.id_persona <> 1 LIMIT 1", nativeQuery = true)
    String findById_Chat_Telegram(String id_chat_telegram);


}

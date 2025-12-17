package com.pj.persistence.repository;

import com.pj.persistence.entity.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IChatRepository extends JpaRepository<Chat, Integer> {

    @Query(value = "SELECT c.id_chat, c.id_persona,c.id_estado, c.id_chat_telegram, c.mensaje, c.fecha, c.hora " +
            "FROM Chat c " +
            "WHERE c.id_chat_telegram = :id_chat_telegram " +
            "ORDER BY c.fecha desc, c.hora desc LIMIT 1 ", nativeQuery = true)
    Chat getLastMessage(@Param("id_chat_telegram") String chat_id);

    @Query(value = "SELECT c.id_chat, c.id_persona,c.id_estado, c.id_chat_telegram,c.mensaje, c.fecha, c.hora " +
            "FROM Chat c " +
            "WHERE c.id_estado IN (:estados) " +
            "AND c.id_chat_telegram = :id_chat_telegram " +
            "ORDER BY c.id_chat desc LIMIT 1 ", nativeQuery = true)
    Chat findTopChatByEstado(@Param("estados") List<Integer> estados, @Param("id_chat_telegram") String id_chat_telegram);

    @Query(value = "SELECT DISTINCT(c.id_chat_telegram) " +
            "FROM Chat c " +
            "WHERE c.id_estado > 2 ", nativeQuery = true)
    List<String> findAllChats();


}
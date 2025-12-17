package com.pj.persistence.service;

import com.pj.persistence.entity.Chat;

import java.util.List;


public interface IChatService {

    Chat getLastMessage(String chat_id);

    boolean save(Chat chat);

    Chat findTopChatByEstado(List<Integer> estados, String id_chat_telegram);

    List<String> findAllChats();

    int getLastStatusIn(String id_chat_telegram, List<Integer> estados);
}

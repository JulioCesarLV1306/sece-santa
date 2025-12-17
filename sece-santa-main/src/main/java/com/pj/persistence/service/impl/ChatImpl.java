package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Chat;
import com.pj.persistence.repository.IChatRepository;
import com.pj.persistence.service.IChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ChatImpl implements IChatService {

    @Autowired
    private IChatRepository repository;

    @Override
    public Chat getLastMessage(String chat_id) {
        Chat chat = null;
        try {
            chat = repository.getLastMessage(chat_id);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (chat == null) {
                chat = new Chat();
            }
        }
        return chat;
    }

    @Override
    public boolean save(Chat chat) {
        boolean flag = false;
        try {
            chat = prepareSave(chat);
            chat = repository.save(chat);
            flag = (chat.getId_chat() > 0) ? true : false;
        } catch (Exception e) {
            System.out.println(e);
        }

        return flag;
    }

    @Override
    public Chat findTopChatByEstado(List<Integer> estados, String id_chat_telegram) {
        Chat chat = null;
        try {
            chat = repository.findTopChatByEstado(estados, id_chat_telegram);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            chat = (chat == null) ? new Chat() : chat;

        }
        return chat;
    }

    @Override
    public List<String> findAllChats() {
        List<String> chats = new ArrayList<>();
        try {
            chats = repository.findAllChats();
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            chats = (chats == null) ? new ArrayList<>() : chats;
        }
        return chats;
    }

    @Override
    public int getLastStatusIn(String id_chat_telegram, List<Integer> estados) {
        int status = 0;
        try {
            Chat chat = findTopChatByEstado(estados, id_chat_telegram);
            status = chat.getEstado().getId_estado();
        } catch (Exception e) {
            System.out.println(e);
        }
        return status;
    }

    private Chat prepareSave(Chat chat) {
        java.util.Date date = new java.util.Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        java.sql.Time sqlTime = new java.sql.Time(date.getTime());
        chat.setFecha(sqlDate);
        chat.setHora(sqlTime);
        return chat;
    }
}

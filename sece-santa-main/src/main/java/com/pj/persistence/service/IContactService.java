package com.pj.persistence.service;

import com.pj.persistence.entity.Contact;

public interface IContactService {

    Contact findByNumber(String number);

    Contact findByChatId(String id_chat_telegram);

    boolean save(Contact contact);

    String findById_Chat_Telegram(String id_chat_telegram);
}

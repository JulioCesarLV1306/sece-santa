package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Contact;
import com.pj.persistence.repository.IContactRepository;
import com.pj.persistence.service.IContactService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ContactImpl implements IContactService {

    @Autowired
    private IContactRepository repository;


    @Override
    public Contact findByNumber(String number) {
        Contact contact = null;
        try {
            if (number.contains("+")) {
                number = number.replaceAll("\\+", "");
            }
            contact = repository.findByNumber(number);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (contact == null) {
                contact = new Contact();
            }
        }
        return contact;

    }

    @Override
    public Contact findByChatId(String id_chat_telegram) {
        Contact contact = null;
        try {
            contact = repository.findByChatId(id_chat_telegram);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            contact = (contact == null) ? new Contact() : contact;

        }
        return contact;

    }

    @Override
    public boolean save(Contact contact) {
        boolean flag = false;
        try {
            Contact c = repository.save(contact);
            flag = (c.getId_contact() > 0) ? true : false;
        } catch (Exception e) {
            System.out.println(e);
        }
        return flag;
    }

    @Override
    public String findById_Chat_Telegram(String id_chat_telegram) {
        String name = "";
        try {
            name = repository.findById_Chat_Telegram(id_chat_telegram);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            name = (name == null) ? "" : name;
        }
        return name;
    }
}

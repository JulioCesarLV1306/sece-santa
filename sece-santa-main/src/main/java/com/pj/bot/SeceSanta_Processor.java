package com.pj.bot;

import com.pj.deposito.entity.Deposito;
import com.pj.deposito.lib.DepositoLib;
import com.pj.enums.*;
import com.pj.persistence.entity.*;
import com.pj.persistence.service.*;
import com.pj.sijdb.entity.Acta;
import com.pj.sijdb.entity.Documento_Digitalizado;
import com.pj.sijdb.entity.Expediente;
import com.pj.sijdb.entity.Resolucion;
import com.pj.sijdb.enums.EProcessStatus;
import com.pj.sijdb.impl.*;
import com.pj.util.*;
import com.pj.util.ftp.FTPDownload;
import com.sun.jersey.api.client.Client;
import com.sun.jersey.api.client.WebResource;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;

@Component
public class SeceSanta_Processor {

    @Autowired
    private final IChatService iChatService;

    @Autowired
    private final IContactService iContactService;

    @Autowired
    private final IExpedienteAuxService iExpedienteAuxService;

    @Autowired
    private final IActaAuxService iActaAuxService;

    @Autowired
    private final IVariableService iVariableService;

    @Autowired
    private final IEstadoService iEstadoService;

    @Autowired
    private final IResolucionAuxService iResolucionAuxService;

    @Autowired
    private final IDDigitalizadoService idDigitalizadoService;

    @Autowired
    private final IDepositoAuxService iDepositoAuxService;

    @Autowired
    private final IEstadisticaService iEstadisticaService;

    private final ExpedienteImpl implExpediente;

    private final EspecialistaImpl implEspecialista;

    private final ActaImpl implActa;

    private final ResolucionImpl implResolucion;

    private final DocumentoDigitalizadoImpl implDocumentoDigitalizado;


    public SeceSanta_Processor(IChatService iChatService, IContactService iContactService, IExpedienteAuxService iExpedienteAuxService,
                               IVariableService iVariableService, IActaAuxService iActaAuxService, IEstadoService iEstadoService, IResolucionAuxService iResolucionAuxService,
                               IDDigitalizadoService idDigitalizadoService, IDepositoAuxService iDepositoAuxService, IEstadisticaService iEstadisticaService) {
        this.iChatService = iChatService;
        this.iContactService = iContactService;
        this.iExpedienteAuxService = iExpedienteAuxService;
        this.iVariableService = iVariableService;
        this.iActaAuxService = iActaAuxService;
        this.iEstadoService = iEstadoService;
        this.iResolucionAuxService = iResolucionAuxService;
        this.idDigitalizadoService = idDigitalizadoService;
        this.iDepositoAuxService = iDepositoAuxService;
        this.iEstadisticaService = iEstadisticaService;
        this.implExpediente = new ExpedienteImpl();
        this.implEspecialista = new EspecialistaImpl();
        this.implActa = new ActaImpl();
        this.implResolucion = new ResolucionImpl();
        this.implDocumentoDigitalizado = new DocumentoDigitalizadoImpl();
    }


    public Chat verifyFirstMessage(String chat_id, String message) {
        Chat chat = getLastMessage(chat_id);
        if (chat.getId_chat() == 0) {
            chat = new Chat(null, new Estado(1), chat_id, message);
            if (iChatService.save(chat)) {
                saveChat(new Chat(new Contact(1), new Estado(1), chat_id, "Bienvenido al Chat del Modulo Penal - CSJSanta.\nPor favor identificate"));
                chat.setFirst_message(true);
            }
        }
        return chat;
    }

    public EContactStatus getContact(Update update) {
        EContactStatus eContactStatus = null;
        Chat chat = iChatService.getLastMessage(String.valueOf(update.getMessage().getChatId()));
        org.telegram.telegrambots.meta.api.objects.Contact tb_contact = update.getMessage().getContact();
        switch (chat.getEstado().getId_estado()) {
            case 1:
                String number = tb_contact.getPhoneNumber();
                if (number.contains("+")) {
                    number = number.replaceAll("\\+", "");
                }
                Contact contact = iContactService.findByNumber(number);
                if (contact.getId_contact() == 0) {
                    contact = new Contact(new Type(9), number, tb_contact.getLastName() + " " + tb_contact.getFirstName(), 0);
                    if (iContactService.save(contact)) {
                        saveChat(new Chat(contact, new Estado(2), String.valueOf(update.getMessage().getChatId()), "Se identifico con el numero: " + number
                                + "\nDebe registrarse en NCPP"));
                        // Mostrar Mensaje con Formatos
                        eContactStatus = EContactStatus.Registration_Form;
                        saveChat(new Chat(new Contact(1), new Estado(2), String.valueOf(update.getMessage().getChatId()), "Persona sin Registrar, Mandando formato..."));
                    }
                } else {
                    if (contact.getState() == 1) {
                        saveChat(new Chat(contact, new Estado(2), String.valueOf(update.getMessage().getChatId()), "Se identifico con el numero: " + number));
                        if (contact.getType().getId_type() == 9) {
                            // Procedmiento para Partes del Proceso
                            eContactStatus = EContactStatus.Identity_Process;
                        } else {
                            saveChat(new Chat(contact, new Estado(3), String.valueOf(update.getMessage().getChatId()), "Persona Registrada, Avanza a Menu Principal"));
                            // Mostrar Menu Principal
                            eContactStatus = EContactStatus.Main_Menu;
                            saveChat(new Chat(new Contact(1), new Estado(3), String.valueOf(update.getMessage().getChatId()), "Mostrando Menu Principal"));
                        }
                    } else {
                        // Mostrar Mensaje Con Formatos...
                        eContactStatus = EContactStatus.Registration_Form;
                        saveChat(new Chat(new Contact(1), new Estado(2), String.valueOf(update.getMessage().getChatId()), "Persona sin Registrar, Mandando formato..."));

                    }
                }
                break;
            case 2:
                // Mostrar Mensaje con Formatos ...
                eContactStatus = EContactStatus.Registration_Form;
                saveChat(new Chat(new Contact(1), new Estado(2), String.valueOf(update.getMessage().getChatId()), "Persona sin Registrar, Mandando formato..."));
                break;
            default:
                // Mostrar Menu Principal
                eContactStatus = EContactStatus.Main_Menu;
                saveChat(new Chat(new Contact(1), new Estado(3), String.valueOf(update.getMessage().getChatId()), "Mostrando Menu Principal"));

                break;

        }
        return eContactStatus;
    }

    public EContactStatus defaultStartProcess(String chat_id) {
        EContactStatus eContactStatus = null;
        Contact contact = iContactService.findByChatId(chat_id);
        if (contact.getState() != 0) {
            if (contact.getType().getId_type() == 8) {
                eContactStatus = EContactStatus.Identity_Process;
            } else {
                saveChat(new Chat(new Contact(1), new Estado(3), chat_id, "Empezando de Nuevo..."));
                eContactStatus = EContactStatus.Main_Menu;
                saveChat(new Chat(new Contact(1), new Estado(3), chat_id, "Mostrando Menu Principal"));
            }
        } else {
            eContactStatus = EContactStatus.Registration_Form;
        }

        return eContactStatus;
    }

    public EDefaultProcessStatus defaultProcess(String chat_id, String message) {
        EDefaultProcessStatus eDefaultProcessStatus = null;
        Chat chat = iChatService.getLastMessage(chat_id);
        chat.setMensaje(message);
        if (chat.getId_chat() == 0) {
            eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Status;
        } else {
            Contact contact = iContactService.findByChatId(chat_id);
            if (contact.getId_contact() == 0) {
                eDefaultProcessStatus = EDefaultProcessStatus.Get_Contact;
            } else {
                if (validateSession(chat.getFecha().toString(), chat.getHora().toString())) {
                    eDefaultProcessStatus = (chat.getContact().getState() == 0) ? EDefaultProcessStatus.Registration_Form : EDefaultProcessStatus.Welcome_User;
                } else {
                    eDefaultProcessStatus = evaluateCommand(chat.getEstado().getId_estado(), chat_id, message, contact.getId_contact());
                }
                chat = copyChat(chat);
                chat.setContact(contact);
                iChatService.save(chat);
            }


        }
        return eDefaultProcessStatus;
    }

    public Object[] searchFilterFile(String chat_id, ECallbackOptions ECallbackOptions) {
        EFileSearchFilter eFileSearchFilter = null;
        Object[] response = new Object[3];
        Contact contact = iContactService.findByChatId(chat_id);
        Chat chat = new Chat(contact, new Estado(8), chat_id, ECallbackOptions.toString());
        iChatService.save(chat);
        Chat filter_chat = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(6, 7)), chat_id);
        Variable variable = iVariableService.findByVariable_name("DB");
        createEstadistica(contact, ECallbackOptions, 1);
        List<Expediente> expedienteList = implExpediente.consultaExpediente(filter_chat.getMensaje(), filter_chat.getEstado().getId_estado(), variable.getVariable_value(), ECallbackOptions.toString(), filter_chat.getContact());
        if (expedienteList.size() == 0) {
            eFileSearchFilter = EFileSearchFilter.File_None;
            response[0] = eFileSearchFilter;
            return response;
        } else if (expedienteList.size() == 1) {
            eFileSearchFilter = EFileSearchFilter.File_Unique;
        } else {
            eFileSearchFilter = EFileSearchFilter.Multiple_File;
        }
        if (saveSearchFiles(expedienteList, contact.getId_contact())) {
            response[0] = eFileSearchFilter;
            response[1] = expedienteList.get(0);
            response[2] = createListFiles(contact.getId_contact(), "");
        } else {
            eFileSearchFilter = EFileSearchFilter.Error_Saving;
            response[0] = eFileSearchFilter;
        }

        return response;
    }


    public Object[] lastDocument(String chat_id) {
        Object[] response = new Object[2];
        EFileSearchFilter eFileSearchFilter = null;
        String message = "";
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(11, 12, 13)), chat_id);
        Contact contact = iContactService.findByChatId(chat_id);
        Chat chat = new Chat(contact, type_document.getEstado(), chat_id, "Ultimo Documento");
        iChatService.save(chat);
        Expediente_Aux expediente_aux = iExpedienteAuxService.getSelectedFile(contact.getId_contact());
        Variable variable = iVariableService.findByVariable_name("DB");
        switch (type_document.getEstado().getId_estado()) {
            case 11:
                List<Acta> actaList = implActa.searchActa(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value());
                if (actaList.size() > 0) {
                    List<Acta> actas = new ArrayList<Acta>();
                    actas.add(actaList.get(0));
                    saveSearchActa(actas, contact.getId_contact(), expediente_aux.getN_unico(), expediente_aux.getN_incidente());
                    eFileSearchFilter = EFileSearchFilter.File_Unique;
                    message = "Se encontró el archivo:\nFecha: " + actaList.get(0).getFecha_creacion() + "\nSumilla: " + actaList.get(0).getDes_audiencia();
                } else {
                    eFileSearchFilter = EFileSearchFilter.File_None;
                }
                break;
            case 12:
                List<Resolucion> resolucionList = implResolucion.searchResolucion(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value());
                if (resolucionList.size() > 0) {
                    List<Resolucion> resolucions = new ArrayList<>();
                    resolucions.add(resolucionList.get(0));
                    saveSearchResolucion(resolucions, contact.getId_contact(), expediente_aux.getN_unico(), expediente_aux.getN_incidente());
                    eFileSearchFilter = EFileSearchFilter.File_Unique;
                    message = "Se encontró el archivo:\nFecha: " + resolucionList.get(0).getFecha_creacion() + "\nResolucion: " + resolucionList.get(0).getNro_resolucion() + "\nSumilla: " + resolucionList.get(0).getSumilla();
                } else {
                    eFileSearchFilter = EFileSearchFilter.File_None;
                }
                break;
            case 13:
                List<Documento_Digitalizado> digitalizados = implDocumentoDigitalizado.searchDocumento(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value());
                if (digitalizados.size() > 0) {
                    List<Documento_Digitalizado> list = new ArrayList<>();
                    list.add(digitalizados.get(0));
                    saveSearchDocumentos(list, contact.getId_contact(), expediente_aux.getN_unico(), expediente_aux.getN_incidente());
                    eFileSearchFilter = EFileSearchFilter.File_Unique;
                    message = "Se encontró el archivo:\nFecha: " + list.get(0).getFecha_asociacion() + "\nSumilla: " + list.get(0).getSumilla();
                } else {
                    eFileSearchFilter = EFileSearchFilter.File_None;
                }
                break;
        }
        response[0] = eFileSearchFilter;
        response[1] = message;
        return response;
    }

    public Object[] searchDocument(String chat_id) {
        Object[] response = null;
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(11, 12, 13)), chat_id);
        Contact contact = iContactService.findByChatId(chat_id);
        Chat chat = new Chat(contact, new Estado(16), chat_id, "Fecha Especifica");
        iChatService.save(chat);
        Expediente_Aux expediente_aux = iExpedienteAuxService.getSelectedFile(contact.getId_contact());
        Variable variable = iVariableService.findByVariable_name("DB");
        switch (type_document.getEstado().getId_estado()) {
            case 11:
                // Actas
                response = searchActas(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value(), contact.getId_contact(), chat.getId_chat_telegram());
                break;
            case 12:
                // Resoluciones
                response = searchResoluciones(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value(), contact.getId_contact(), chat.getId_chat_telegram());
                break;
            case 13:
                // Documentos Digitalizados
                response = searchDocumentosDigitalizados(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value(), contact.getId_contact(), chat.getId_chat_telegram());
                break;
        }

        return response;

    }


    private Object[] searchActas(String n_unico, int n_incidente, String variable_value, int id_persona, String chat_id) {
        Object[] response = new Object[2];
        EFileSearchFilter eFileSearchFilter;
        List<Acta> actaList = implActa.searchActa(n_unico, n_incidente, variable_value);
        String message = "";
        if (!saveSearchActa(actaList, id_persona, n_unico, n_incidente)) {
            eFileSearchFilter = EFileSearchFilter.Error_Saving;
            System.out.println("Erroooooooooor!!!!!!!! Guardando Actaaaaaas!!!");
        }
        if (actaList.size() == 0) {
            eFileSearchFilter = EFileSearchFilter.File_None;
        } else if (actaList.size() == 1) {
            eFileSearchFilter = EFileSearchFilter.File_Unique;
            message = "Se encontró solo un archivo:\nFecha: " + actaList.get(0).getFecha_creacion() + "\nSumilla: " + actaList.get(0).getDes_audiencia();
        } else {
            eFileSearchFilter = EFileSearchFilter.Multiple_File;
            message = createListActa(id_persona, chat_id);
        }
        response[0] = eFileSearchFilter;
        response[1] = message;
        return response;
    }


    private Object[] searchResoluciones(String n_unico, int n_incidente, String variable_value, int id_persona, String chat_id) {
        Object[] response = new Object[2];
        EFileSearchFilter eFileSearchFilter = null;
        List<Resolucion> resolucionList = implResolucion.searchResolucion(n_unico, n_incidente, variable_value);
        String message = "";
        if (!saveSearchResolucion(resolucionList, id_persona, n_unico, n_incidente)) {
            eFileSearchFilter = EFileSearchFilter.Error_Saving;
            System.out.println("Erroooooooooor!!!!!!!! Guardando Resoluciones!!!");
        }
        if (resolucionList.size() == 0) {
            eFileSearchFilter = EFileSearchFilter.File_None;
        } else if (resolucionList.size() == 1) {
            eFileSearchFilter = EFileSearchFilter.File_Unique;
            message = "Se encontró solo un archivo:\nFecha: " + resolucionList.get(0).getFecha_creacion() + "\nResolucion: " + resolucionList.get(0).getNro_resolucion() + "\nSumilla: " + resolucionList.get(0).getSumilla();
        } else {
            eFileSearchFilter = EFileSearchFilter.Multiple_File;
            message = createListResolucion(id_persona, chat_id);
        }
        response[0] = eFileSearchFilter;
        response[1] = message;
        return response;
    }


    private Object[] searchDocumentosDigitalizados(String n_unico, int n_incidente, String variable_value, int id_persona, String chat_id) {
        Object[] response = new Object[2];
        EFileSearchFilter eFileSearchFilter = null;
        String message = "";
        List<Documento_Digitalizado> digitalizados = implDocumentoDigitalizado.searchDocumento(n_unico, n_incidente, variable_value);
        if (!saveSearchDocumentos(digitalizados, id_persona, n_unico, n_incidente)) {
            eFileSearchFilter = EFileSearchFilter.Error_Saving;
            System.out.println("Erroooooooooor!!!!!!!! Guardando Documentos Digitalizados!!!");
        }
        if (digitalizados.size() == 0) {
            eFileSearchFilter = EFileSearchFilter.File_None;
        } else if (digitalizados.size() == 1) {
            eFileSearchFilter = EFileSearchFilter.File_Unique;
            message = "Se encontró solo un archivo:\nFecha: " + digitalizados.get(0).getFecha_asociacion() + "\nSumilla: " + digitalizados.get(0).getSumilla();
        } else {
            eFileSearchFilter = EFileSearchFilter.Multiple_File;
            message = createListDocumento(id_persona, chat_id);

        }
        response[0] = eFileSearchFilter;
        response[1] = message;
        return response;
    }


    public Contact findTelegramContact(String phone_number) {
        return iContactService.findByNumber(phone_number);
    }

    public Contact findContactByIdChat(String chat_id) {
        return iContactService.findByChatId(chat_id);
    }

    public Chat getLastMessage(String chat_id) {
        return iChatService.getLastMessage(chat_id);
    }

    public void saveChat(Chat chat) {
        iChatService.save(chat);
    }


    /**
     * Validamos la Sesion, 5 minutos de inactividad y reiniciamos todo el proceso
     *
     * @return Verdadero si ya pasaron 7 minutos o más.
     */
    private boolean validateSession(String fecha, String hora) {
        boolean flag = false;
        Date date = new Date();
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        java.sql.Time sqlTime = new java.sql.Time(date.getTime());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date dateChat = sdf.parse(fecha);
            Date dateSistema = sdf.parse(sqlDate.toString());
            if (dateChat.compareTo(dateSistema) == 0) {
                sdf = new SimpleDateFormat("HH:mm");
                dateChat = sdf.parse(hora);
                dateSistema = sdf.parse(sqlTime.toString());
                Calendar cal = Calendar.getInstance();
                cal.setTime(dateChat);
                cal.add(Calendar.MINUTE, 5);
                dateChat = cal.getTime();
                if (dateChat.compareTo(dateSistema) == 0 || dateChat.compareTo(dateSistema) < 0) {
                    flag = true;
                }
            } else {
                flag = true;
            }

        } catch (Exception e) {
            System.out.println(e);
        }
        return flag;
    }

    private EDefaultProcessStatus evaluateCommand(int status, String chat_id, String message, int id_contact) {
        EDefaultProcessStatus eDefaultProcessStatus = null;
        switch (status) {
            case 1:
                // No Compartio Contacto
                eDefaultProcessStatus = EDefaultProcessStatus.Get_Contact;
                break;
            case 2:
                // Compartio Contacto pero no esta registrado en NCPP
                eDefaultProcessStatus = EDefaultProcessStatus.Registration_Form;
                break;
            case 3:
                // No Selecciono Opcion del Menu Principal
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_Main_Menu;
                break;
            case 4:
                // Pop Process
                if (message.trim().length() == 8) {
                    eDefaultProcessStatus = EDefaultProcessStatus.Correct_IdCard_POP;
                } else {
                    eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_IdCard_POP;
                }
                break;
            case 5:
                // No Selecciono Opcion del Menu de Busqueda de Expediente
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_Exp_Menu;
                break;
            case 6:
                // Buscando por Numero de Expediente
                if (message.contains("-")) {
                    String[] parts = message.split("-");
                    if (parts[0].length() <= 5 && parts[1].length() == 4) {
                        eDefaultProcessStatus = EDefaultProcessStatus.Correct_Format_Exp;
                    } else {
                        eDefaultProcessStatus = EDefaultProcessStatus.Invalid_Format_Exp;
                    }
                } else {
                    eDefaultProcessStatus = EDefaultProcessStatus.Invalid_Format_Exp;
                }

                break;
            case 7:
                // Buscando por DNI del Imputado
                eDefaultProcessStatus = (message.length() == 8 && StringUtils.isNumeric(message)) ? EDefaultProcessStatus.Correct_IdCard : EDefaultProcessStatus.Invalid_IdCard;
                break;
            case 8:
                // No Selecciono Opcion de Menu de Filtro de Busqueda
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_Search_Filter;
                break;
            case 9:
                // Mostrando lista de Expedientes
                if (StringUtils.isNumeric(message.trim())) {
                    int index = Integer.parseInt(message.trim());
                    if (index > 0) {
                        int max_row = iExpedienteAuxService.getMaxRow(id_contact);
                        if (index <= max_row) {
                            iExpedienteAuxService.updateSelectedRow(id_contact, Integer.parseInt(message.trim()));
                            eDefaultProcessStatus = EDefaultProcessStatus.Correct_Number_Row_Exp;
                        } else {
                            eDefaultProcessStatus = EDefaultProcessStatus.Out_Of_Range_Exp;
                        }
                    } else {
                        eDefaultProcessStatus = EDefaultProcessStatus.Zero_Exp;
                    }

                } else {
                    eDefaultProcessStatus = EDefaultProcessStatus.Is_Not_a_Number_Exp;
                }
                break;
            case 10:
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_File_Menu;
                break;
            case 11:
                // Actas
            case 12:
                // Resoluciones
            case 13:
                // Documentos Digitalizados
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_Search_Type_Menu;
                break;
            case 14:
                // Registro de Firmas
                break;
            case 15:
                //Reporte de Depositos
                break;
            case 16:
                // Fecha Especifica
                if (StringUtils.isNumeric(message.trim())) {
                    int index = Integer.parseInt(message.trim());
                    if (index > 0) {
                        eDefaultProcessStatus = verifyRowNumber(chat_id, id_contact, message);
                    } else {
                        eDefaultProcessStatus = EDefaultProcessStatus.Zero_Document;
                    }

                } else {
                    eDefaultProcessStatus = EDefaultProcessStatus.Is_Not_a_Number_Document;
                }
                break;
            case 17:
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_Send_Menu;
                break;
            case 18:
                eDefaultProcessStatus = EDefaultProcessStatus.Incorrect_Option_Last_Menu;
                break;
            case 19:
                eDefaultProcessStatus = EDefaultProcessStatus.Welcome_User;
                break;
            case 20:
                eDefaultProcessStatus = EDefaultProcessStatus.Masivo;
                break;
            case 21:
                break;
            case 22:
                break;
            case 23:


        }
        return eDefaultProcessStatus;
    }


    private EDefaultProcessStatus verifyRowNumber(String chat_id, int id_contact, String message) {
        EDefaultProcessStatus eDefaultProcessStatus = null;
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(11, 12, 13)), chat_id);
        int max_row = 0;
        switch (type_document.getEstado().getId_estado()) {
            case 11:
                max_row = iActaAuxService.getMaxRow(id_contact);
                break;
            case 12:
                max_row = iResolucionAuxService.getMaxRow(id_contact);
                break;
            case 13:
                max_row = idDigitalizadoService.getMaxRow(id_contact);
                break;
        }
        if (Integer.parseInt(message.trim()) <= max_row) {
            switch (type_document.getEstado().getId_estado()) {
                case 11:
                    iActaAuxService.updateSelectedRow(id_contact, Integer.parseInt(message.trim()));
                    break;
                case 12:
                    iResolucionAuxService.updateSelectedRow(id_contact, Integer.parseInt(message.trim()));
                    break;
                case 13:
                    idDigitalizadoService.updateSelectedRow(id_contact, Integer.parseInt(message.trim()));
                    break;
            }
            eDefaultProcessStatus = EDefaultProcessStatus.Correct_Number_Row_Document;
        } else {
            eDefaultProcessStatus = EDefaultProcessStatus.Out_Of_Range_Document;
        }
        return eDefaultProcessStatus;
    }


    /**
     * Creamos lista para visualizar de los Expedientes
     *
     * @param id_persona = Persona que esta buscando
     * @return Visualizacion creada
     */
    public String createListFiles(int id_persona, String chat_id) {
        if (id_persona == 0) {
            Contact contact = iContactService.findByChatId(chat_id);
            id_persona = contact.getId_contact();
        }
        String lista_expediente = "Ingrese Numero de la Fila \n";
        List<Expediente_Aux> list = iExpedienteAuxService.getSearch(id_persona);
        for (Expediente_Aux expediente : list) {
            lista_expediente += "[Fila " + expediente.getRow_number() + "]\n -" + expediente.getNumber_file() + "\n -"
                    + expediente.getOrgano() + "\n -" + expediente.getSumilla() + "\n";
        }
        return lista_expediente;
    }

    /**
     * Creamos lista para visualizar de los Expedientes
     *
     * @param id_persona = Persona que esta buscando
     * @return Visualizacion creada
     */
    public String createListActa(int id_persona, String chat_id) {
        if (id_persona == 0) {
            Contact contact = iContactService.findByChatId(chat_id);
            id_persona = contact.getId_contact();
        }
        String lista_acta = "Ingrese Numero de la Fila \n";
        List<Acta_Aux> list = iActaAuxService.getSearch(id_persona);
        for (Acta_Aux acta : list) {
            lista_acta += "[Fila " + acta.getRow_number() + "]\n -Fecha: " + acta.getF_creacion() + "\n -" + acta.getX_desc_audiencia() + "\n";
        }
        return lista_acta;
    }

    public String createListResolucion(int id_persona, String chat_id) {
        if (id_persona == 0) {
            Contact contact = iContactService.findByChatId(chat_id);
            id_persona = contact.getId_contact();
        }
        String lista_resolucion = "Ingrese Numero de la Fila \n";
        List<Resolucion_Aux> list = iResolucionAuxService.getSearch(id_persona);
        for (Resolucion_Aux resolucion_aux : list) {
            lista_resolucion += "[Fila " + resolucion_aux.getRow_number() + "]\n -Fecha: " + resolucion_aux.getF_creacion() + "\n -Resolucion: " + resolucion_aux.getX_resolucion() + "\n -Sumilla: " + resolucion_aux.getSumilla() + "\n";
        }
        return lista_resolucion;
    }


    public String createListDocumento(int id_persona, String chat_id) {
        if (id_persona == 0) {
            Contact contact = iContactService.findByChatId(chat_id);
            id_persona = contact.getId_contact();
        }
        String lista_documento = "Ingrese Numero de la Fila \n";
        List<DDigitalizado_Aux> list = idDigitalizadoService.getSearch(id_persona);
        for (DDigitalizado_Aux dDigitalizado_aux : list) {
            lista_documento += "[Fila " + dDigitalizado_aux.getRow_number() + "]\n -Fecha: " + dDigitalizado_aux.getFecha_asociacion() + "\n -Sumilla: " + dDigitalizado_aux.getSumilla() + "\n";
        }
        return lista_documento;
    }

    public Expediente_Aux getSelectedFile(String chat_id) {
        Contact contact = iContactService.findByChatId(chat_id);
        Expediente_Aux eaux = iExpedienteAuxService.getSelectedFile(contact.getId_contact());
        return eaux;
    }

    public String getLegalSpecialist(String chat_id) {
        String specialist = "";
        Variable variable = iVariableService.findByVariable_name("DB");
        Expediente_Aux expediente_aux = getSelectedFile(chat_id);
        specialist = implEspecialista.getEspecialista(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable.getVariable_value());
        return specialist;
    }


    public Estado lastStatus(String chat_id) {
        return iEstadoService.lastStatus(chat_id);
    }

    public String createListDocument(String chat_id) {
        String response = "";
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(11, 12, 13)), chat_id);
        switch (type_document.getEstado().getId_estado()) {
            case 11:
                //Actas
                response = createListActa(0, chat_id);
                break;
            case 12:
                //Resoluciones
                response = createListResolucion(0, chat_id);
                break;
            case 13:
                // Documentos Digitalizados
                response = createListDocumento(0, chat_id);
                break;
        }
        return response;
    }

    public DownloadAssistant sendDocument(String chat_id) {
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(4, 11, 12, 13, 15)), chat_id);
        Contact contact = iContactService.findByChatId(chat_id);
        Variable variable = iVariableService.findByVariable_name("DB");
        DownloadAssistant downloadAssitant = null;
        switch (type_document.getEstado().getId_estado()) {
            case 4:
                // POP
                downloadAssitant = createPOP(type_document, variable.getVariable_value());
                break;
            case 11:
                // Actas
                downloadAssitant = getFTPAct(contact.getId_contact(), variable.getVariable_value());
                createEstadistica(contact, ECallbackOptions.Acta, 1);
                break;
            case 12:
                // Resoluciones
                downloadAssitant = getFTPResolution(contact.getId_contact(), variable.getVariable_value());
                createEstadistica(contact, ECallbackOptions.Resolucion, 1);
                break;
            case 13:
                // Documentos Digitalizados
                downloadAssitant = getFTPDocumento(contact.getId_contact(), variable.getVariable_value());
                createEstadistica(contact, ECallbackOptions.DDigitalizados, 1);
                break;
            case 15:
                //Depositos
                downloadAssitant = createDeposit(contact.getId_contact(), variable.getVariable_value());
                createEstadistica(contact, ECallbackOptions.Depositos, 1);
                break;
        }
        createEstadistica(contact, ECallbackOptions.Chat, 1);
        int pageCount = getPages(downloadAssitant);
        if (pageCount != 0) {
            createEstadistica(contact, ECallbackOptions.Terminar, pageCount);
        }

        return downloadAssitant;
    }

    public int getDeposit(String chat_id) {
        int numberOfDeposits = 0;
        Contact contact = iContactService.findByChatId(chat_id);
        Expediente_Aux expediente_aux = iExpedienteAuxService.getSelectedFile(contact.getId_contact());
        createEstadistica(contact, ECallbackOptions.Depositos, 1);
        DepositoLib depositoWs = new DepositoLib();
        List<Deposito> depositoList = new ArrayList<>();
        try {
            depositoList = depositoWs.searchforFile(expediente_aux.getN_unico(), expediente_aux.getN_incidente());
        } catch (IOException e) {
            System.out.println(e);
        } finally {
            depositoList = (depositoList == null) ? new ArrayList<>() : depositoList;
        }
        if (depositoList.size() > 0) {
            numberOfDeposits = depositoList.size();
            int i = 1;
            iDepositoAuxService.disableOldSearch(contact.getId_contact());
            for (Deposito deposito : depositoList) {
                Deposito_Aux depositoAux = new Deposito_Aux(expediente_aux.getN_unico(),
                        expediente_aux.getN_incidente(), contact.getId_contact(), i, deposito.getnDeposito(),
                        deposito.getDepositante(), deposito.getMoneda(), deposito.getMonto(), deposito.getEstado());
                iDepositoAuxService.save(depositoAux);
            }
            i++;
        }
        return numberOfDeposits;
    }


    public List<DownloadAssistant> getAllDocuments(String chat_id) {
        Contact contact = iContactService.findByChatId(chat_id);
        Expediente_Aux expediente_aux = iExpedienteAuxService.getSelectedFile(contact.getId_contact());
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(11, 12, 13)), chat_id);
        FileDownloader fileDownloader = new FileDownloader();
        switch (type_document.getEstado().getId_estado()) {
            case 11:
                fileDownloader.setActa(true);
                break;
            case 12:
                fileDownloader.setResolucion(true);
                break;
            case 13:
                fileDownloader.setDigitalizado(true);
                break;
        }
        List<DownloadAssistant> assistantList = FileImpl.downloadAllFiles(new DownloaderRequest(expediente_aux.getN_unico(), expediente_aux.getN_incidente()
                , fileDownloader, true, "D:\\convertDocument\\", "T:" + type_document.getId_chat_telegram()));
        return assistantList;
    }

    public DownloadAssistant createUniqueFile(String chat_id, List<DownloadAssistant> assistants) {
        DownloadAssistant assistant = new DownloadAssistant();
        Contact contact = iContactService.findByChatId(chat_id);
        Expediente_Aux expediente_aux = iExpedienteAuxService.getSelectedFile(contact.getId_contact());
        Chat type_document = iChatService.findTopChatByEstado(new ArrayList<>(Arrays.asList(4, 11, 12, 13, 15)), chat_id);
        String type = "";
        switch (type_document.getEstado().getId_estado()) {
            case 11:
                type = "A";
                break;
            case 12:
                type = "R";
                break;
            case 13:
                type = "DD";
                break;
        }

        List<String> assitantList = FTPDownload.downloadFiles(assistants);
        if (CreateDirectory.create(chat_id, "Completo", assistants.get(0))) {
            if (ConvertDocument.mergeFiles(assitantList, assistants.get(0).getLocal_route(), expediente_aux.getNumber_file() + "_" + type + ".pdf")) {
                // Archivo creado con Éxito
                Memory.put("T:" + chat_id, new TrackingResponse(assistants.size(), assistants.size(), EProcessStatus.CompleteDownload));
                assistant.setLocal_route(assistants.get(0).getLocal_route());
                assistant.setNew_file_name(expediente_aux.getNumber_file() + ".pdf");
            } else {
                // "Error al unir archivos"
            }
        }


        return assistant;
    }


    private DownloadAssistant getFTPAct(int contact_id, String variable_value) {
        Acta_Aux acta_aux = iActaAuxService.getSelectedFile(contact_id);
        DownloadAssistant downloadAssitant = null;
        if (Integer.parseInt(acta_aux.getN_audiencia()) != 0) {
            // Acta Antigua
            downloadAssitant = implActa.getOldActa(acta_aux.getN_audiencia(), acta_aux.getF_creacion().toString(), variable_value);
        } else {
            // Acta Nueva
            downloadAssitant = implActa.getNewActa(acta_aux.getN_unico(), String.valueOf(acta_aux.getN_incidente()), acta_aux.getF_creacion().toString(), variable_value);
        }
        if (downloadAssitant != null) {
            // Creando Ruta
            if (CreateDirectory.create(String.valueOf(contact_id), "Acta", downloadAssitant)) {
                downloadAssitant = FTPDownload.download(downloadAssitant);
            } else {
                // Error Creando Ruta
            }


        } else {
            // Error obteniendo Datos para FTP
        }
        return downloadAssitant;
    }


    private DownloadAssistant getFTPResolution(int contact_id, String variable_value) {
        Resolucion_Aux resolucion_aux = iResolucionAuxService.getSelectedFile(contact_id);
        DownloadAssistant downloadAssitant = null;
        downloadAssitant = implResolucion.getResolucion(resolucion_aux.getN_unico(), resolucion_aux.getN_incidente(), resolucion_aux.getF_creacion(), variable_value);
        if (downloadAssitant != null) {
            // Creando Ruta
            if (CreateDirectory.create(String.valueOf(contact_id), "Resolucion", downloadAssitant)) {
                downloadAssitant = FTPDownload.download(downloadAssitant);
            } else {
                // Error Creando Ruta
            }
        }
        return downloadAssitant;
    }

    private DownloadAssistant getFTPDocumento(int contact_id, String variable_value) {
        DDigitalizado_Aux dDigitalizado_aux = idDigitalizadoService.getSelectedFile(contact_id);
        DownloadAssistant downloadAssitant = null;
        downloadAssitant = implDocumentoDigitalizado.getDocumento(dDigitalizado_aux.getN_unico(), dDigitalizado_aux.getN_incidente(), variable_value, dDigitalizado_aux.getFecha_asociacion().toString());
        if (downloadAssitant != null) {
            // Creando Ruta
            if (CreateDirectory.create(String.valueOf(contact_id), "Documento_Digitalizado", downloadAssitant)) {
                downloadAssitant = FTPDownload.download(downloadAssitant);
            } else {
                // Error Creando Ruta
            }
        }
        return downloadAssitant;
    }

    private DownloadAssistant createDeposit(int contact_id, String variable_value) {
        List<Deposito_Aux> deposito_auxList = iDepositoAuxService.getSearch(contact_id);
        Expediente_Aux expediente_aux = iExpedienteAuxService.getSelectedFile(contact_id);
        String filenameJasper = "D:\\psanta\\jsf\\resource\\sece\\Depositos.jasper";
        String format_file = implExpediente.getFormatFile(expediente_aux.getN_unico(), expediente_aux.getN_incidente(), variable_value);
        DownloadAssistant downloadAssitant = new DownloadAssistant();
        List<Deposito> depositoList = new ArrayList<>();
        for (Deposito_Aux depositoAux : deposito_auxList) {
            Deposito deposito = new Deposito();
            deposito.setnDeposito(depositoAux.getNdeposito());
            deposito.setDepositante(depositoAux.getDepositante());
            deposito.setEstado(depositoAux.getEstado());
            deposito.setMoneda(depositoAux.getMoneda());
            deposito.setMonto(depositoAux.getMonto());
            depositoList.add(deposito);
        }
        try {
            if (CreateDirectory.create(String.valueOf(contact_id), "Deposito", downloadAssitant)) {
                HashMap<String, Object> parameters = new HashMap<String, Object>();
                parameters.put("expediente", format_file);
                parameters.put("Image", "D:\\psanta\\jsf\\resource\\images");
                File jasper = new File(filenameJasper);
                JasperPrint jasperPrint = JasperFillManager.fillReport(jasper.getPath(), parameters,
                        new JRBeanCollectionDataSource(depositoList));
                final File tempFile = new File(downloadAssitant.getLocal_route() + "\\" + format_file + ".pdf");
                JasperExportManager.exportReportToPdfStream(jasperPrint, new FileOutputStream(tempFile));
                downloadAssitant.setNew_file_name(format_file + ".pdf");
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return downloadAssitant;

    }


    private DownloadAssistant createPOP(Chat chat, String variable_value) {
        DownloadAssistant downloadAssitant = new DownloadAssistant();
        InputStream inputStream = null;
        OutputStream outputStream = null;
        try {
            Client c = Client.create();
            WebResource resource = c.resource("http://192.168.177.102:9000/PopWs/search/" + chat.getMensaje());
            inputStream = resource.get(InputStream.class);

            if (CreateDirectory.create(String.valueOf(chat.getContact().getId_contact()), "Documento_Digitalizado", downloadAssitant)) {
                // write the inputStream to a FileOutputStream
                File f = new File(downloadAssitant.getLocal_route() + "POP_" + chat.getMensaje() + ".pdf");
                outputStream = new FileOutputStream(f);

                int read = 0;
                byte[] bytes = new byte[1024];

                while ((read = inputStream.read(bytes)) != -1) {
                    outputStream.write(bytes, 0, read);
                }
                downloadAssitant.setNew_file_name("POP_" + chat.getMensaje() + ".pdf");
            }


        } catch (Exception e) {

        } finally {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            if (outputStream != null) {
                try {
                    outputStream.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }

            }
        }
        return downloadAssitant;
    }


    /**
     * Creamos lista para visualizar de los Expedientes
     *
     * @param expedientes = Lista de Expedientes
     * @return Visualizacion creada
     */
    private boolean saveSearchFiles(List<Expediente> expedientes, int id_persona) {
        boolean flag = false;
        int c = 1;
        try {
            iExpedienteAuxService.disableOldSearch(id_persona);
            if (expedientes.size() == 1) {
                Expediente_Aux expediente_aux = new Expediente_Aux(expedientes.get(0).getUnico(), Integer.parseInt(expedientes.get(0).getIncidente()), id_persona, c, expedientes.get(0).getNumero_expediente(), expedientes.get(0).getSumilla(), expedientes.get(0).getOrgano(), "S");
                iExpedienteAuxService.save(expediente_aux);
                flag = true;
            } else if (expedientes.size() > 1) {
                for (Expediente expediente : expedientes) {
                    Expediente_Aux expediente_aux = new Expediente_Aux(expediente.getUnico(), Integer.parseInt(expediente.getIncidente()), id_persona, c, expediente.getNumero_expediente(), expediente.getSumilla(), expediente.getOrgano(), "N");
                    iExpedienteAuxService.save(expediente_aux);
                    c++;
                }
                flag = true;
            }

        } catch (Exception e) {
            flag = false;
        }
        return flag;
    }

    private boolean saveSearchActa(List<Acta> actaList, int id_persona, String n_unico, int n_incidente) {
        boolean flag;
        int c = 1;
        try {
            iActaAuxService.disableOldSearch(id_persona);
            if (actaList.size() == 1) {
                Acta_Aux acta_aux = new Acta_Aux(n_unico, n_incidente, id_persona, c, actaList.get(0).getNaudiencia(), actaList.get(0).getDes_audiencia(), actaList.get(0).getFecha_creacion());
                acta_aux.setIs_selected("S");
                iActaAuxService.save(acta_aux);
            } else if (actaList.size() > 1) {
                for (Acta acta : actaList) {
                    Acta_Aux acta_aux = new Acta_Aux(n_unico, n_incidente, id_persona, c, acta.getNaudiencia(), acta.getDes_audiencia(), acta.getFecha_creacion());
                    iActaAuxService.save(acta_aux);
                    c++;
                }
            }

            flag = true;
        } catch (Exception e) {
            flag = false;
        }
        return flag;
    }


    private boolean saveSearchResolucion(List<Resolucion> resolucionList, int id_persona, String n_unico, int n_incidente) {
        boolean flag;
        int c = 1;
        try {
            iResolucionAuxService.disableOldSearch(id_persona);
            if (resolucionList.size() == 1) {
                Resolucion_Aux resolucion_aux = new Resolucion_Aux(n_unico, n_incidente, id_persona, c, resolucionList.get(0).getNro_resolucion(), resolucionList.get(0).getFecha_creacion(), resolucionList.get(0).getSumilla());
                resolucion_aux.setIs_selected("S");
                iResolucionAuxService.save(resolucion_aux);
            } else if (resolucionList.size() > 1) {
                for (Resolucion resolucion : resolucionList) {
                    Resolucion_Aux resolucion_aux = new Resolucion_Aux(n_unico, n_incidente, id_persona, c, resolucion.getNro_resolucion(), resolucion.getFecha_creacion(), resolucion.getSumilla());
                    iResolucionAuxService.save(resolucion_aux);
                    c++;
                }
            }
            flag = true;
        } catch (Exception e) {
            flag = false;
        }
        return flag;
    }


    private boolean saveSearchDocumentos(List<Documento_Digitalizado> digitalizados, int id_persona, String n_unico, int n_incidente) {
        boolean flag;
        int c = 1;
        try {
            idDigitalizadoService.disableOldSearch(id_persona);
            if (digitalizados.size() == 1) {
                DDigitalizado_Aux dDigitalizado_aux = new DDigitalizado_Aux(n_unico, n_incidente, id_persona, c, digitalizados.get(0).getFecha_asociacion(), digitalizados.get(0).getSumilla());
                dDigitalizado_aux.setIs_selected("S");
                idDigitalizadoService.save(dDigitalizado_aux);
            } else if (digitalizados.size() > 1) {
                for (Documento_Digitalizado documento_digitalizado : digitalizados) {
                    DDigitalizado_Aux dDigitalizado_aux = new DDigitalizado_Aux(n_unico, n_incidente, id_persona, c, documento_digitalizado.getFecha_asociacion(), documento_digitalizado.getSumilla());
                    idDigitalizadoService.save(dDigitalizado_aux);
                    c++;
                }
            }
            flag = true;
        } catch (Exception e) {
            flag = false;
        }
        return flag;
    }

    private Chat copyChat(Chat chat) {
        Chat new_chat = new Chat();
        new_chat.setContact(chat.getContact());
        new_chat.setId_chat_telegram(chat.getId_chat_telegram());
        new_chat.setEstado(chat.getEstado());
        new_chat.setMensaje(chat.getMensaje());
        return new_chat;
    }


    private int getPages(DownloadAssistant assitant) {
        PDDocument pdfDoc = null;
        int pageCount = 0;
        try {
            pdfDoc = PDDocument.load(new File(assitant.getLocal_route() + "\\" + assitant.getNew_file_name()));
            pageCount = pdfDoc.getNumberOfPages();

        } catch (IOException ex) {
            ex.printStackTrace();
        } finally {
            try {
                pdfDoc.close();
            } catch (Exception e) {

            }
        }
        return pageCount;
    }

    private void createEstadistica(Contact contact, ECallbackOptions eCallbackOptions, int increment) {
        switch (eCallbackOptions) {
            case Penal:
            case Extincion:
                iEstadisticaService.update(contact, EEstadisticaOptions.consulta, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.penal, increment);
                break;
            case Laboral:
                iEstadisticaService.update(contact, EEstadisticaOptions.consulta, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.laboral, increment);
                break;
            case Familia:
                iEstadisticaService.update(contact, EEstadisticaOptions.consulta, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.familia, increment);
                break;
            case Civil:
                iEstadisticaService.update(contact, EEstadisticaOptions.consulta, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.civil, increment);
                break;
            case Todos:
                iEstadisticaService.update(contact, EEstadisticaOptions.consulta, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.penal, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.laboral, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.familia, increment);
                iEstadisticaService.update(contact, EEstadisticaOptions.civil, increment);
                break;
            case Acta:
                iEstadisticaService.update(contact, EEstadisticaOptions.acta, increment);
                break;
            case Resolucion:
                iEstadisticaService.update(contact, EEstadisticaOptions.resolucion, increment);
                break;
            case DDigitalizados:
                iEstadisticaService.update(contact, EEstadisticaOptions.digitalizado, increment);
                break;
            case Depositos:
                iEstadisticaService.update(contact, EEstadisticaOptions.deposito, increment);
                break;
            case Chat:
                iEstadisticaService.update(contact, EEstadisticaOptions.chat, increment);
                break;
            case Correo:
                iEstadisticaService.update(contact, EEstadisticaOptions.email, increment);
                break;
        }
        if (increment != 1) {
            iEstadisticaService.update(contact, EEstadisticaOptions.papel, increment);
        }
    }


    public boolean isAdministrator(String chat_id) {
        Contact contact = iContactService.findByChatId(chat_id);
        boolean administrator = (contact.getType().getId_type() == 1) ? true : false;
        return administrator;
    }

    public List<String> getChatsforPersonalMessage() {
        return iChatService.findAllChats();
    }

    public String getNameContact(String id_chat_telegram) {
        return iContactService.findById_Chat_Telegram(id_chat_telegram);
    }


    public int getLastStatusIn(String id_chat_telegram, List<Integer> estados) {
        return iChatService.getLastStatusIn(id_chat_telegram, estados);
    }

}

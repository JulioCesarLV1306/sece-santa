package com.pj.bot;

import com.fransoft.telegramchatbot.AbstractTelegramLongPollingBot;
import com.fransoft.telegramchatbot.bo.TelegramCommand;
import com.pj.enums.ECallbackOptions;
import com.pj.enums.EContactStatus;
import com.pj.enums.EDefaultProcessStatus;
import com.pj.enums.EFileSearchFilter;
import com.pj.persistence.entity.Chat;
import com.pj.persistence.entity.Contact;
import com.pj.persistence.entity.Estado;
import com.pj.sijdb.entity.Expediente;
import com.pj.sijdb.enums.EProcessStatus;
import com.pj.util.DownloadAssistant;
import com.pj.util.Memory;
import com.pj.util.TrackingResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class SeceSanta_Bot extends AbstractTelegramLongPollingBot {

    public static final String COMMAND_START = "/start";
    public static final String COMMAND_MASIVO = "/masivo";
    public static final String COMMAND_EXIT = "salir";
    private final SeceSanta_Processor processor;
    private final SeceSanta_Message message;
    private static final Logger logger = LoggerFactory.getLogger(SeceSanta_Bot.class);


    public SeceSanta_Bot(
            @Value("${sece_santa.name}") String botUsername,
            @Value("${sece_santa.apikey}") String apiKey,
            @Value("${sece_santa.function}") String botFunction,
            SeceSanta_Processor processor,
            SeceSanta_Message message) {
        this.botUsername = botUsername;
        this.apiKey = apiKey;
        this.botFunction = botFunction;
        this.processor = processor;
        this.message = message;
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (update.hasMessage()) {
            if (update.getMessage().hasText()) {
                switch (update.getMessage().getText().toLowerCase()) {
                    case COMMAND_START:
                        processStart(update);
                        break;
                    case COMMAND_MASIVO:
                        if (this.processor.isAdministrator(getChatId(update))) {
                            this.sendMessage(new TelegramCommand(update).sendMessage("Ingrese Mensaje Masivo", false));
                            this.processor.saveChat(new Chat(new Contact(1), new Estado(20), getChatId(update), "Ingresando a Mensaje Masivo"));
                        } else {
                            this.sendMessage(new TelegramCommand(update).sendMessage("Comando solo para Administradores, Usted no tiene acceso...", false));
                        }
                        break;
                    case COMMAND_EXIT:
                        exit(update);
                        break;
                    default:
                        defaultProcess(update);
                        break;
                }

            } else if (update.getMessage().hasContact()) {
                processContact(update);
            } else {
                this.sendMessage(new TelegramCommand(update).sendMessage("No Valido", false));
            }
        } else if (update.hasCallbackQuery()) {
            callbackQuery(update);

        }
    }


    private void processStart(Update update) {
        try {
            this.sendMessage(this.message.welcomeMessage(new TelegramCommand((update))));
            //Verifiy First Message
            Chat chat = this.processor.verifyFirstMessage(getChatId(update), update.getMessage().getText());
            if (chat.isFirst_message()) {
                // Get Contact
                this.sendMessage(this.message.requestContact(getChatId(update)));
            } else {
                // Evalue Options
                switch (chat.getEstado().getId_estado()) {
                    case 1:
                        this.sendMessage(this.message.requestContact(getChatId(update)));
                        break;
                    case 2:
                        this.sendMessage(this.message.registrationFrom(new TelegramCommand(update)));
                        break;
                    default:
                        EContactStatus EContactStatus = this.processor.defaultStartProcess(getChatId(update));
                        switch (EContactStatus) {
                            case Registration_Form:
                                this.sendMessage(this.message.registrationFrom(new TelegramCommand(update)));
                                break;
                            case Main_Menu:
                                this.sendMessage(this.message.mainMenu(getChatId(update)));
                                break;
                            case Identity_Process:
                                break;
                        }
                        break;
                }
            }
            //     this.sendMessage(this.processor.start(new TelegramCommand(update, null)));
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }

    private void processContact(Update update) {
        try {
            EContactStatus EContactStatus = this.processor.getContact(update);
            switch (EContactStatus) {
                case Registration_Form:
                    this.sendMessage(this.message.registrationFrom(new TelegramCommand(update)));
                    break;
                case Identity_Process:
                    break;
                case Main_Menu:
                    this.sendMessage(this.message.registeredUser(new TelegramCommand(update), this.processor.findTelegramContact(update.getMessage().getContact().getPhoneNumber()).getName()));
                    this.sendMessage(this.message.mainMenu(getChatId(update)));
                    break;
                case None:
                    this.sendMessage(this.message.errorMessage(new TelegramCommand(update)));
                    break;

            }
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
    }


    private void callbackQuery(Update update) {
        ECallbackOptions eCallbackOptions = ECallbackOptions.valueOf(update.getCallbackQuery().getData());
        switch (eCallbackOptions) {
            case POP:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Principio de Oportunidad", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(4), getChatId(update), "Principio de Oportunidad"));
                this.sendMessage(new TelegramCommand(update).sendMessage("Ingrese DNI del Imputado", false));
                break;
            case Consulta_Expedientes:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Consulta de Expedientes", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(5), getChatId(update), "Consulta de Expedientes"));
                this.sendMessage(this.message.consultaExpedientesMenu(getChatId(update)));
                break;
            case Numero_Expediente:
                this.processor.saveChat(new Chat(new Contact(1), new Estado(6), getChatId(update), "Buscando por Numero de Expediente"));
                this.sendMessage(new TelegramCommand(update).sendMessage("Ingrese Número de Expediente", false));
                break;
            case DNI_Imputado:
                this.processor.saveChat(new Chat(new Contact(1), new Estado(7), getChatId(update), "Buscando por DNI del imputado"));
                this.sendMessage(new TelegramCommand(update).sendMessage("Ingrese DNI del imputado", false));
                break;
            case Penal:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Materia Penal\nUn momento por favor...", false));
                fileSearchProcess(this.processor.searchFilterFile(getChatId(update), eCallbackOptions), update);
                break;
            case Familia:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Materia Familia\nUn momento por favor...", false));
                fileSearchProcess(this.processor.searchFilterFile(getChatId(update), eCallbackOptions), update);
                break;
            case Laboral:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Materia Laboral\nUn momento por favor...", false));
                fileSearchProcess(this.processor.searchFilterFile(getChatId(update), eCallbackOptions), update);
                break;
            case Civil:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Materia Civil\nUn momento por favor...", false));
                fileSearchProcess(this.processor.searchFilterFile(getChatId(update), eCallbackOptions), update);
                break;
            case Extincion:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Materia Extinción\nUn momento por favor...", false));
                fileSearchProcess(this.processor.searchFilterFile(getChatId(update), eCallbackOptions), update);
                break;
            case Todos:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Todas la Materias\nUn momento por favor...", false));
                fileSearchProcess(this.processor.searchFilterFile(getChatId(update), eCallbackOptions), update);
                break;
            case Volver_FiltroBusqueda:
                this.sendMessage(new TelegramCommand(update).sendMessage("Regresando ...", false));
                int status = this.processor.getLastStatusIn(getChatId(update), new ArrayList<>(Arrays.asList(6, 7)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(status), getChatId(update), "Regresando a: "));
                break;
            case Volver_FiltroDocumentos:
            case Volver_FiltroBusquedaArchivo:
            case Correo:
                this.sendMessage(new TelegramCommand(update).sendMessage("Opción en Mantenimiento...\nSeleccione otra opción por favor", false));
                break;
            case Acta:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Actas\nUn momento por favor...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(11), getChatId(update), "Solicitando Actas de Audiencia"));
                this.sendMessage(this.message.filtroBusquedaArchivos(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(11), getChatId(update), "Mostrando Menu de Busqueda de Archivos"));
                break;
            case Resolucion:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Resolución\nUn momento por favor...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(12), getChatId(update), "Solicitando Resoluciones"));
                this.sendMessage(this.message.filtroBusquedaArchivos(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(12), getChatId(update), "Mostrando Menu de Busqueda de Archivos"));
                break;
            case DDigitalizados:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Documentos Digitalizados\nUn momento por favor...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(13), getChatId(update), "Solicitando Documentos Digitalizados"));
                this.sendMessage(this.message.filtroBusquedaArchivos(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(13), getChatId(update), "Mostrando Menu de Busqueda de Archivos"));
                break;
            case RFirmas:
                this.sendMessage(new TelegramCommand(update).sendMessage("Opción en Mantenimiento...\nRegresando", false));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                break;
            case Depositos:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Depositos\nUn momento por favor...", false));
                int numberOfDeposits = this.processor.getDeposit(getChatId(update));
                if (numberOfDeposits > 0) {
                    this.processor.saveChat(new Chat(this.processor.findContactByIdChat(getChatId(update)), new Estado(15), getChatId(update), "Buscando Depositos..."));
                    this.sendMessage(this.message.opcionesEnvioMenu(getChatId(update)));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(17), getChatId(update), "Mostrando Menu de Opciones de Envio"));
                } else {
                    this.sendMessage(new TelegramCommand(update).sendMessage("No se encontró Depositos en el Expediente.\nMostrando Menu Otra vez", false));
                    this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));

                }


                /**
                 this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Registro de Firmas\nUn momento por favor...", false));
                 this.processor.saveChat(new Chat(new Contact(1), new Estado(14), getChatId(update), "Solicitando Registro de Firmas"));
                 **/
                break;
            case EspLegal:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Especialista Legal\nUn momento por favor...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Solicitando Especialista Legal"));
                String specialist = this.processor.getLegalSpecialist(getChatId(update));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Especialista Legal :" + specialist));
                this.sendMessage(new TelegramCommand(update).sendMessage("Especialista Legal :" + specialist, false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                break;

            case Fecha_Especifica:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Fecha Especifica\nUn momento por favor...", false));
                documentSearchProcess(this.processor.searchDocument(getChatId(update)), update);
                break;
            case Ultimo_Documento:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Ultimo Documento\nUn momento por favor...", false));
                documentSearchProcess(this.processor.lastDocument(getChatId(update)), update);
                break;
            case Todos_Documentos:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Todos\nRecuerde que se descargarán todos los documentos encontrados y se unirán en un solo archivo. Esto puede llevar un tiempo.\nUn momento por favor...", false));
                List<DownloadAssistant> assistantList = this.processor.getAllDocuments(getChatId(update));
                if (assistantList.size() == 0) {
                    this.sendMessage(new TelegramCommand(update).sendMessage("No se encontró ningún archivo solicitado.\nRegresando al Menú principal...", false));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                    this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                } else {
                    this.sendMessage(new TelegramCommand(update).sendMessage("Se encontraron " + assistantList.size() + " documentos...\nEmpezará la descarga...", false));
                    getAllDocuments(update, assistantList);
                }
                break;
            case Chat:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Enviar Aqui\nUn momento por favor...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(17), getChatId(update), "Selecciono Enviar al chat"));
                DownloadAssistant downloadAssitant = this.processor.sendDocument(getChatId(update));
                if (!sendDocument(downloadAssitant, update)) {
                    this.sendMessage(new TelegramCommand(update).sendMessage("Ocurrió un Error obteniendo Archivo.\nRegresando...", false));
                    String exp = this.processor.getSelectedFile(getChatId(update)).getNumber_file();
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Selecciono Expediente: " + exp));
                    this.sendMessage(new TelegramCommand(update).sendMessage("Seleccionó Expediente: " + exp, false));
                    this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                }
                break;
            case Mismo_Expediente:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Mismo Expediente\nBuscando por el mismo Expediente...", false));
                String exp = this.processor.getSelectedFile(getChatId(update)).getNumber_file();
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Selecciono Expediente: " + exp));
                this.sendMessage(new TelegramCommand(update).sendMessage("Seleccionó Expediente: " + exp, false));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                break;
            case Otro_Expediente:
                this.sendMessage(new TelegramCommand(update).sendMessage("Usted Seleccionó: Otro Expediente\nBuscando por otro expediente...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(5), getChatId(update), "Consulta de Expedientes"));
                this.sendMessage(this.message.consultaExpedientesMenu(getChatId(update)));
                break;
            case Terminar:
                this.processor.saveChat(new Chat(new Contact(1), new Estado(19), getChatId(update), "Chat Terminado"));
                this.sendMessage(new TelegramCommand(update).sendMessage("Muchas Gracias por utilizar el SECE_Santa.\nPara volver a utilizar el Servicio, envie cualquier palabra.", false));
                break;
        }
    }

    private void defaultProcess(Update update) {
        EDefaultProcessStatus EDefaultProcessStatus = this.processor.defaultProcess(getChatId(update), update.getMessage().getText());
        switch (EDefaultProcessStatus) {
            case Get_Contact:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe Compartir Contacto para continuar...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(1), getChatId(update), "No Compartio Contacto, mandando solicitud otra vez"));
                this.sendMessage(this.message.requestContact(getChatId(update)));
                break;
            case Registration_Form:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe registrarse, indicaciones abajo.", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(2), getChatId(update), "No se registro en NCPP, No avanza a Menu"));
                this.sendMessage(this.message.registrationFrom(new TelegramCommand(update)));
                break;
            case Welcome_User:
                Contact contact = this.processor.findContactByIdChat(getChatId(update));
                this.sendMessage(this.message.registeredUser(new TelegramCommand(update), contact.getName() + " - " + contact.getType().getName()));
                this.sendMessage(this.message.mainMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(3), getChatId(update), "Bienvenido de Nuevo, Mostrando Menu Principal"));
                break;
            case Incorrect_Option_Main_Menu:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar algunas de las opciones...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(3), getChatId(update), "No Selecciono opcion valida en menu principal"));
                this.sendMessage(this.message.mainMenu(getChatId(update)));
                break;
            case Incorrect_IdCard_POP:
                this.sendMessage(new TelegramCommand(update).sendMessage("DNI no valido", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(4), getChatId(update), "No ingreso DNI Valido en POP"));
                this.sendMessage(this.message.mainMenu(getChatId(update)));
                break;
            case Incorrect_Option_Exp_Menu:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar algunas de las opciones...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(5), getChatId(update), "No Selecciono opcion valida en menu de Consulta de Exp"));
                this.sendMessage(this.message.consultaExpedientesMenu(getChatId(update)));
                break;
            case Invalid_Format_Exp:
                this.sendMessage(new TelegramCommand(update).sendMessage("Formato NO valido... ", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(6), getChatId(update), "Formato invalido de exp."));
                this.sendMessage(new TelegramCommand(update).sendMessage("Ingrese Número de Expediente", false));
                break;
            case Correct_Format_Exp:
                this.processor.saveChat(new Chat(new Contact(1), new Estado(8), getChatId(update), "Formato valido de exp."));
                this.sendMessage(this.message.filtroBusquedaMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(8), getChatId(update), "Mostrando Menú Filtro de busqueda"));
                break;
            case Correct_IdCard:
                this.processor.saveChat(new Chat(new Contact(1), new Estado(8), getChatId(update), "DNI valido"));
                this.sendMessage(this.message.filtroBusquedaMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(8), getChatId(update), "Mostrando Menú Filtro de busqueda"));
                break;
            case Invalid_IdCard:
                this.sendMessage(new TelegramCommand(update).sendMessage("DNI no valido", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(7), getChatId(update), "DNI no valido"));
                this.sendMessage(new TelegramCommand(update).sendMessage("Ingrese Nro de DNI", false));

                break;
            case Incorrect_Option_Search_Filter:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar alguna especialidad...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(8), getChatId(update), "No Selecciono opcion valida en menu de Filtro de Busqueda"));
                this.sendMessage(this.message.filtroBusquedaMenu(getChatId(update)));
                break;
            case Is_Not_a_Number_Exp:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe Ingresar SOLO el Número de la Fila Por favor ...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(9), getChatId(update), "No Ingreso Numero en La lista de Expedientes"));
                this.sendMessage(new TelegramCommand(update).sendMessage(this.processor.createListFiles(0, getChatId(update)), false));
                break;
            case Out_Of_Range_Exp:
                this.sendMessage(new TelegramCommand(update).sendMessage("El número ingresado no puede ser Mayor a los registros mostrados", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(9), getChatId(update), "Ingreso Numero demasiado alto"));
                this.sendMessage(new TelegramCommand(update).sendMessage(this.processor.createListFiles(0, getChatId(update)), false));
                break;
            case Zero_Exp:
                this.sendMessage(new TelegramCommand(update).sendMessage("El número ingresado no puede ser CERO :(", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(9), getChatId(update), "Ingreso 0 - Expediente"));
                this.sendMessage(new TelegramCommand(update).sendMessage(this.processor.createListFiles(0, getChatId(update)), false));
                break;
            case Correct_Number_Row_Exp:
                String exp = this.processor.getSelectedFile(getChatId(update)).getNumber_file();
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Selecciono Expediente: " + exp));
                this.sendMessage(new TelegramCommand(update).sendMessage("Seleccionó Expediente: " + exp, false));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                break;
            case Incorrect_Option_File_Menu:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar algun tipo de documento...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "No Selecciono opcion valida en menu de Documentos Disponibles"));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                break;
            case Incorrect_Option_Search_Type_Menu:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar algun tipo de busqueda...", false));
                this.processor.saveChat(new Chat(new Contact(1), this.processor.lastStatus(getChatId(update)), getChatId(update), "No Selecciono opcion valida en menu de Tipo de Busqueda"));
                this.sendMessage(this.message.filtroBusquedaArchivos(getChatId(update)));
                break;
            case Is_Not_a_Number_Document:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe Ingresar SOLO el Número de la Fila Por favor ...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(16), getChatId(update), "No Ingreso Numero en la lista de fecha especifica"));
                this.sendMessage(new TelegramCommand(update).sendMessage(this.processor.createListDocument(getChatId(update)), false));
                break;
            case Out_Of_Range_Document:
                this.sendMessage(new TelegramCommand(update).sendMessage("El número ingresado no puede ser Mayor a los registros mostrados", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(16), getChatId(update), "Ingreso Numero demasiado alto"));
                this.sendMessage(new TelegramCommand(update).sendMessage(this.processor.createListDocument(getChatId(update)), false));
                break;
            case Zero_Document:
                this.sendMessage(new TelegramCommand(update).sendMessage("El número ingresado no puede ser CERO :(", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(16), getChatId(update), "Ingreso 0 - Documentos"));
                this.sendMessage(new TelegramCommand(update).sendMessage(this.processor.createListDocument(getChatId(update)), false));
                break;
            case Correct_IdCard_POP:
            case Correct_Number_Row_Document:
                this.sendMessage(this.message.opcionesEnvioMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(17), getChatId(update), "Mostrando Menu de Opciones de Envio"));
                break;
            case Incorrect_Option_Send_Menu:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar algun Tipo de envio...", false));
                this.processor.saveChat(new Chat(new Contact(1), this.processor.lastStatus(getChatId(update)), getChatId(update), "No Selecciono opcion valida en menu de Tipo de envio"));
                this.sendMessage(this.message.opcionesEnvioMenu(getChatId(update)));
                break;
            case Incorrect_Option_Last_Menu:
                this.sendMessage(new TelegramCommand(update).sendMessage("Debe seleccionar alguna opcion...", false));
                this.processor.saveChat(new Chat(new Contact(1), this.processor.lastStatus(getChatId(update)), getChatId(update), "No Selecciono opcion valida en ultimo Menu"));
                this.sendMessage(this.message.opcionesUltimoMenu(getChatId(update)));
                break;
            case Masivo:
                processMasivo(update);
                break;
        }

    }

    private boolean sendDocument(DownloadAssistant downloadAssitant, Update update) {
        boolean flag = false;
        try {
            if (downloadAssitant != null) {
                InputFile inputFile = new InputFile();
                inputFile.setMedia(new File(downloadAssitant.getLocal_route() + downloadAssitant.getNew_file_name()));
                this.sendDocument(new TelegramCommand(update).sendDoc(inputFile));
                if (downloadAssitant.getNew_file_name().substring(0, 3).equalsIgnoreCase("POP")) {
                    this.sendMessage(this.message.mainMenu(getChatId(update)));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(3), getChatId(update), "Mostrando Menu Principal"));
                } else {
                    this.sendMessage(this.message.opcionesUltimoMenu(getChatId(update)));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(18), getChatId(update), "Mostrando Ultimo Menu"));
                }
                flag = true;
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return flag;
    }


    private void fileSearchProcess(Object[] response, Update update) {
        EFileSearchFilter eFileSearchFilters = (EFileSearchFilter) response[0];
        switch (eFileSearchFilters) {
            case File_None:
                this.sendMessage(new TelegramCommand(update).sendMessage("No se encontró ningun expediente. \n Recuerde verificar bien el número ingresado y presentar el formato correspondiente.", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(5), getChatId(update), "No se encontro expediente, se muestra Menú Principal"));
                this.sendMessage(this.message.consultaExpedientesMenu(getChatId(update)));
                break;
            case File_Unique:
                Expediente expediente = (Expediente) response[1];
                this.sendMessage(new TelegramCommand(update).sendMessage("Seleccionó Expediente: " + expediente.getNumero_expediente(), false));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Selecciono Expediente: " + expediente.getNumero_expediente()));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                break;
            case Multiple_File:
                this.sendMessage(new TelegramCommand(update).sendMessage(response[2].toString(), false));
                String message = (response[2].toString().length() > 499) ? response[2].toString().substring(0, 499) : response[2].toString();
                this.processor.saveChat(new Chat(new Contact(1), new Estado(9), getChatId(update), message));
                break;
            case Error_Saving:
                this.sendMessage(new TelegramCommand(update).sendMessage("Ocurrió un error... Empezando otra vez", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(5), getChatId(update), "Ocurrio un Error en busqueda de Expediente"));
                this.sendMessage(this.message.consultaExpedientesMenu(getChatId(update)));
                break;
        }
    }

    private void documentSearchProcess(Object[] response, Update update) {
        EFileSearchFilter eFileSearchFilter = (EFileSearchFilter) response[0];

        switch (eFileSearchFilter) {
            case File_None:
                this.sendMessage(new TelegramCommand(update).sendMessage("El Expediente seleccionado no cuenta con ningún documento en el Sistema.\nRegresando...", false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(16), getChatId(update), "El Expediente seleccionado no cuenta con ningún documento el Sistema"));
                this.sendMessage(this.message.filtroDocumentosMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(10), getChatId(update), "Mostrando Menu de Documentos Disponibles"));
                break;
            case File_Unique:
                this.sendMessage(new TelegramCommand(update).sendMessage(response[1].toString(), false));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(16), getChatId(update), response[1].toString()));
                this.sendMessage(this.message.opcionesEnvioMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(17), getChatId(update), "Mostrando Menu de Opciones de Envio"));
                break;
            case Multiple_File:
                this.sendMessage(new TelegramCommand(update).sendMessage(response[1].toString(), false));
                String message = (response[1].toString().length() > 499) ? response[1].toString().substring(0, 499) : response[1].toString();
                this.processor.saveChat(new Chat(new Contact(1), new Estado(16), getChatId(update), message));
                break;
        }
    }

    private void processMasivo(Update update) {
        this.sendMessage(new TelegramCommand(update).sendMessage("Obteniendo Chats ...", false));
        List<String> chats = this.processor.getChatsforPersonalMessage();
        if (chats.size() > 0) {
            for (String chat_telegram : chats) {
                String name = this.processor.getNameContact(chat_telegram);
                try {
                    this.sendMessage(this.message.sendPersonalMessage(chat_telegram, "Hola " + name + " el Sece_Santa te informa: \n" + update.getMessage().getText()));
                    this.sendMessage(new TelegramCommand(update).sendMessage("Mensaje Enviado a: " + name, false));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(20), getChatId(update), "Mensaje Enviado a: " + name));

                } catch (Exception e) {
                    this.sendMessage(new TelegramCommand(update).sendMessage("Mensaje NO pudo ser enviado a: " + name, false));
                    this.processor.saveChat(new Chat(new Contact(1), new Estado(20), getChatId(update), "Mensaje NO pudo ser enviado a: " + name));
                }
            }
            this.sendMessage(new TelegramCommand(update).sendMessage("Mensaje Masivo enviado a todos los contactos.\\nVolviendo al principio.", false));
        } else {
            this.sendMessage(new TelegramCommand(update).sendMessage("Ocurrió un Error obteniendo Chats, Regresando ...", false));
            this.processor.saveChat(new Chat(new Contact(1), new Estado(20), getChatId(update), "Ocurrio un error obteniendo chats\nVolviendo..."));
            this.processor.saveChat(new Chat(new Contact(1), new Estado(3), getChatId(update), "Mostrando Menu principal"));
        }
        this.sendMessage(this.message.mainMenu(getChatId(update)));

    }

    private void exit(Update update) {
        Estado estado = this.processor.lastStatus(getChatId(update));
        if (estado.getId_estado() > 2) {
            this.sendMessage(new TelegramCommand(update).sendMessage("Regresando ...", false));
            this.processor.saveChat(new Chat(new Contact(1), new Estado(3), getChatId(update), "Mostrando Menu principal"));
            this.sendMessage(this.message.mainMenu(getChatId(update)));

        } else {
            this.sendMessage(new TelegramCommand(update).sendMessage("Comando no Valido.", false));
            this.sendMessage(this.message.requestContact(getChatId(update)));

        }
    }

    private void getAllDocuments(Update update, List<DownloadAssistant> assistants) {
        Thread tracking = new Thread(() -> {
            TrackingResponse response = null;
            while (response == null) {
                try {
                    response = (TrackingResponse) Memory.get("T:" + getChatId(update));
                } catch (Exception e) {
                }
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            while (response.getEProcessStatus() != EProcessStatus.CompleteDownload) {
                response = (TrackingResponse) Memory.get("T:" + getChatId(update));
                String text = "";
                switch (response.getEProcessStatus()) {
                    case Downloading:
                        text = "Descargando : " + response.getWorkedFiles() + " de " + response.getTotalFiles() + " Archivos.";
                        break;
                    case CompleteDownload:
                        text = "Descarga Completada\nSe enviará el archivo, un momento...";
                        break;
                    case Merging:
                        text = "Uniendo Archivos: " + response.getWorkedFiles() + " de " + response.getTotalFiles();
                        break;
                    case FileCreated:
                        text = "Archivo Creado";
                        break;
                }
                this.sendMessage(new TelegramCommand(update).sendMessage(text, false));
                try {
                    Thread.sleep(5000);
                } catch (Exception e) {
                    System.out.println(e);
                }
            }
        });
        tracking.start();
        DownloadAssistant assistant = this.processor.createUniqueFile(getChatId(update), assistants);
        if (assistant.getLocal_route() != null) {
            if (!sendDocument(assistant, update)) {
                this.sendMessage(new TelegramCommand(update).sendMessage("No se puedo enviar el archivo..", false));
                this.sendMessage(this.message.mainMenu(getChatId(update)));
                this.processor.saveChat(new Chat(new Contact(1), new Estado(3), getChatId(update), "Mostrando Menu Principal"));
            }
        } else {
            this.sendMessage(new TelegramCommand(update).sendMessage("No se puedo crear el Archivo...", false));
        }
    }


    private String getChatId(Update update) {
        String chat_id = "";
        if (update.getMessage() == null) {
            chat_id = String.valueOf(update.getCallbackQuery().getMessage().getChatId());
        } else {
            chat_id = String.valueOf(update.getMessage().getChatId());
        }

        return chat_id;
    }


}

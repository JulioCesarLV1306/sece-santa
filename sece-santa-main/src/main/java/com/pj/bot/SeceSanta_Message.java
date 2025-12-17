package com.pj.bot;

import com.fransoft.telegramchatbot.bo.TelegramCommand;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow;

import java.util.ArrayList;
import java.util.List;

@Component
public class SeceSanta_Message {
    public SendMessage welcomeMessage(TelegramCommand telegramCommand) {
        return telegramCommand.sendMessage("Bienvenido al Chat del Modulo Penal - CSJSanta.", false);
    }

    public SendMessage errorMessage(TelegramCommand telegramCommand) {
        return telegramCommand.sendMessage("Ocurrió un Error Fatal!", false);
    }

    public SendMessage requestContact(String chat_id) {
        KeyboardButton kbk = new KeyboardButton();
        kbk.setText("Identificate AQUI");
        kbk.setRequestContact(true);
        kbk.setRequestLocation(false);
        SendMessage message = new SendMessage();
        message.setChatId(chat_id);
        message.setText("Por favor identificate");
        ReplyKeyboardMarkup keyboardMarkup = new ReplyKeyboardMarkup();
        List<KeyboardRow> keyboard = new ArrayList<>();
        KeyboardRow row = new KeyboardRow();
        row.add(kbk);
        keyboard.add(row);
        keyboardMarkup.setKeyboard(keyboard);
        message.setReplyMarkup(keyboardMarkup);
        return message;
    }

    public SendMessage registrationFrom(TelegramCommand telegramCommand) {
        return telegramCommand.sendMessage("Para registrarse debe llenar el formato :\nProcesos NO Penales: "
                + "https://drive.google.com/file/d/1f_Nai3lg_wCu6YEJOIFMvMcOW5Gr14JE/view \n"
                + "Procesos Penales: \n-Abogado Libre: \n"
                + "https://drive.google.com/file/d/1IIlM4eZGuvzwZo9ZN3pAzGu3_JjC4PpA/view \n"
                + "-Fiscales: \n"
                + "https://drive.google.com/file/d/1Z9P104QrqdRzmdtD8dNitRpMu3qlif5N/view \n"
                + "-Asistente Fiscal: \n"
                + "https://drive.google.com/file/d/1jieQjvxnKFThNxjNXNOOpU1m1Aebk3LO/view \n"
                + "Enviar Formato por whatsapp a cualquiera de los siguientes Números: \n- Joe Suarez Davalos: 976047865\n- Andree Velarde Zimic: 977 458 391 ", true);
    }


    public SendMessage registeredUser(TelegramCommand telegramCommand, String name) {
        return telegramCommand.sendMessage("Bienvenido: " + name + ".", true);
    }

    public SendMessage mainMenu(String chat_id) {
        InlineKeyboardMarkup inlineKeyboardMarkupMainMenu = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonArrayListMainMenu = new ArrayList<>();
        InlineKeyboardButton inlineButtonExpediente = new InlineKeyboardButton();
        inlineButtonExpediente.setText("Consulta de Expedientes");
        inlineButtonExpediente.setCallbackData("Consulta_Expedientes");
        inlineKeyboardButtonArrayListMainMenu.add(inlineButtonExpediente);

        List<InlineKeyboardButton> secondlineKeyboardButtonArrayListMainMenu = new ArrayList<>();
        InlineKeyboardButton inlineButtonPop = new InlineKeyboardButton();
        inlineButtonPop.setText("Principio de Oportunidad");
        inlineButtonPop.setCallbackData("POP");

        secondlineKeyboardButtonArrayListMainMenu.add(inlineButtonPop);

        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonArrayListMainMenu);
        rowList.add(secondlineKeyboardButtonArrayListMainMenu);
        inlineKeyboardMarkupMainMenu.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("¿Qué Desea Buscar?");
        sendMessage.setReplyMarkup(inlineKeyboardMarkupMainMenu);
        return sendMessage;
    }

    public SendMessage consultaExpedientesMenu(String chat_id) {
        InlineKeyboardMarkup inlineKeyboardMarkup = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonArrayList = new ArrayList<>();
        InlineKeyboardButton inlineButtonConsulta = new InlineKeyboardButton();
        inlineButtonConsulta.setText("Numero de Expedientes");
        inlineButtonConsulta.setCallbackData("Numero_Expediente");
        InlineKeyboardButton inlineButtonImputado = new InlineKeyboardButton();
        inlineButtonImputado.setText("DNI del Imputado");
        inlineButtonImputado.setCallbackData("DNI_Imputado");
        inlineKeyboardButtonArrayList.add(inlineButtonConsulta);
        inlineKeyboardButtonArrayList.add(inlineButtonImputado);
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonArrayList);
        inlineKeyboardMarkup.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("¿Cómo Desea Buscar?");
        sendMessage.setReplyMarkup(inlineKeyboardMarkup);
        return sendMessage;
    }

    public SendMessage filtroBusquedaMenu(String chat_id) {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonListOne = new ArrayList<>();
        InlineKeyboardButton inlineButtonPenal = new InlineKeyboardButton();
        inlineButtonPenal.setText("Penal");
        inlineButtonPenal.setCallbackData("Penal");
        inlineKeyboardButtonListOne.add(inlineButtonPenal);
        InlineKeyboardButton inlineButtonFamilia = new InlineKeyboardButton();
        inlineButtonFamilia.setText("Familia");
        inlineButtonFamilia.setCallbackData("Familia");
        inlineKeyboardButtonListOne.add(inlineButtonFamilia);
        InlineKeyboardButton inlineButtonCivil = new InlineKeyboardButton();
        inlineButtonCivil.setText("Civil");
        inlineButtonCivil.setCallbackData("Civil");
        inlineKeyboardButtonListOne.add(inlineButtonCivil);
        List<InlineKeyboardButton> inlineKeyboardButtonListTwo = new ArrayList<>();
        InlineKeyboardButton inlineButtonLaboral = new InlineKeyboardButton();
        inlineButtonLaboral.setText("Laboral");
        inlineButtonLaboral.setCallbackData("Laboral");
        inlineKeyboardButtonListTwo.add(inlineButtonLaboral);
        InlineKeyboardButton inlineButtonExtincion = new InlineKeyboardButton();
        inlineButtonExtincion.setText("Extincion");
        inlineButtonExtincion.setCallbackData("Extincion");
        inlineKeyboardButtonListTwo.add(inlineButtonExtincion);
        InlineKeyboardButton inlineButtonTodos = new InlineKeyboardButton();
        inlineButtonTodos.setText("Todos");
        inlineButtonTodos.setCallbackData("Todos");
        inlineKeyboardButtonListTwo.add(inlineButtonTodos);
        List<InlineKeyboardButton> inlineKeyboardButtonListThree = new ArrayList<>();

        InlineKeyboardButton inlineButtonVolver = new InlineKeyboardButton();
        inlineButtonVolver.setText("Volver");
        inlineButtonVolver.setCallbackData("Volver_FiltroBusqueda");
        inlineKeyboardButtonListThree.add(inlineButtonVolver);
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonListOne);
        rowList.add(inlineKeyboardButtonListTwo);
        rowList.add(inlineKeyboardButtonListThree);
        keyboardMarkup.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("¿En qué especialidad desea buscar?");
        sendMessage.setReplyMarkup(keyboardMarkup);
        return sendMessage;
    }


    public SendMessage filtroDocumentosMenu(String chat_id) {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonListOneRow = new ArrayList<>();
        InlineKeyboardButton inlineButtonActas = new InlineKeyboardButton();
        inlineButtonActas.setText("Acta de Audiencia");
        inlineButtonActas.setCallbackData("Acta");
        inlineKeyboardButtonListOneRow.add(inlineButtonActas);
        InlineKeyboardButton inlineButtonResolucion = new InlineKeyboardButton();
        inlineButtonResolucion.setText("Resolucion");
        inlineButtonResolucion.setCallbackData("Resolucion");
        inlineKeyboardButtonListOneRow.add(inlineButtonResolucion);
        List<InlineKeyboardButton> inlineKeyboardButtonListTwoRow = new ArrayList<>();
        InlineKeyboardButton inlineButtonDD = new InlineKeyboardButton();
        inlineButtonDD.setText("Documen. Digitalizados");
        inlineButtonDD.setCallbackData("DDigitalizados");
        inlineKeyboardButtonListTwoRow.add(inlineButtonDD);
        InlineKeyboardButton inlineButtonDepositos = new InlineKeyboardButton();
        inlineButtonDepositos.setText("Depositos");
        inlineButtonDepositos.setCallbackData("Depositos");
        inlineKeyboardButtonListTwoRow.add(inlineButtonDepositos);
        List<InlineKeyboardButton> inlineKeyboardButtonListThreeRow = new ArrayList<>();
        InlineKeyboardButton inlineRegistroFirma = new InlineKeyboardButton();
        inlineRegistroFirma.setText("Registro de Firmas");
        inlineRegistroFirma.setCallbackData("RFirmas");
        inlineKeyboardButtonListThreeRow.add(inlineRegistroFirma);
        InlineKeyboardButton inlineEspLegal = new InlineKeyboardButton();
        inlineEspLegal.setText("Especialista Legal");
        inlineEspLegal.setCallbackData("EspLegal");
        inlineKeyboardButtonListThreeRow.add(inlineEspLegal);
        List<InlineKeyboardButton> inlineKeyboardButtonListFourRow = new ArrayList<>();
        InlineKeyboardButton inlineVolver = new InlineKeyboardButton();
        inlineVolver.setText("Volver");
        inlineVolver.setCallbackData("Volver_FiltroDocumentos");
        inlineKeyboardButtonListFourRow.add(inlineVolver);
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonListOneRow);
        rowList.add(inlineKeyboardButtonListTwoRow);
        rowList.add(inlineKeyboardButtonListThreeRow);
        rowList.add(inlineKeyboardButtonListFourRow);
        keyboardMarkup.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("¿Qué Necesita?");
        sendMessage.setReplyMarkup(keyboardMarkup);
        return sendMessage;
    }


    public SendMessage filtroBusquedaArchivos(String chat_id) {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonListOneRow = new ArrayList<>();
        InlineKeyboardButton inlineButtonFE = new InlineKeyboardButton();
        inlineButtonFE.setText("Fecha Especifica");
        inlineButtonFE.setCallbackData("Fecha_Especifica");
        inlineKeyboardButtonListOneRow.add(inlineButtonFE);
        InlineKeyboardButton inlineButtonUltimo = new InlineKeyboardButton();
        inlineButtonUltimo.setText("Ultimo Documento");
        inlineButtonUltimo.setCallbackData("Ultimo_Documento");
        inlineKeyboardButtonListOneRow.add(inlineButtonUltimo);
        List<InlineKeyboardButton> inlineKeyboardButtonListTwoRow = new ArrayList<>();
        /**
         InlineKeyboardButton inlineButtonTodo = new InlineKeyboardButton();
         inlineButtonTodo.setText("Todo");
         inlineButtonTodo.setCallbackData("Todos_Documentos");
         inlineKeyboardButtonListTwoRow.add(inlineButtonTodo);
         **/
        InlineKeyboardButton inlineButtonVolver = new InlineKeyboardButton();
        inlineButtonVolver.setText("Volver");
        inlineButtonVolver.setCallbackData("Volver_FiltroBusquedaArchivo");
        inlineKeyboardButtonListTwoRow.add(inlineButtonVolver);
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonListOneRow);
        rowList.add(inlineKeyboardButtonListTwoRow);
        keyboardMarkup.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("Seleccione tipo de búsqueda:");
        sendMessage.setReplyMarkup(keyboardMarkup);
        return sendMessage;
    }

    public SendMessage opcionesEnvioMenu(String chat_id) {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonListOneRow = new ArrayList<>();
        InlineKeyboardButton inlineButtonCorreo = new InlineKeyboardButton();
        inlineButtonCorreo.setText("Enviar a mi Correo");
        inlineButtonCorreo.setCallbackData("Correo");
        inlineKeyboardButtonListOneRow.add(inlineButtonCorreo);
        InlineKeyboardButton inlineButtonChat = new InlineKeyboardButton();
        inlineButtonChat.setText("Enviar aqui");
        inlineButtonChat.setCallbackData("Chat");
        inlineKeyboardButtonListOneRow.add(inlineButtonChat);
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonListOneRow);
        keyboardMarkup.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("¿A dónde desea que le envíe el archivo?");
        sendMessage.setReplyMarkup(keyboardMarkup);
        return sendMessage;
    }

    public SendMessage opcionesUltimoMenu(String chat_id) {
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<InlineKeyboardButton> inlineKeyboardButtonListOneRow = new ArrayList<>();
        InlineKeyboardButton inlineButtonMExpediente = new InlineKeyboardButton();
        inlineButtonMExpediente.setText("Mismo Expediente");
        inlineButtonMExpediente.setCallbackData("Mismo_Expediente");
        inlineKeyboardButtonListOneRow.add(inlineButtonMExpediente);
        InlineKeyboardButton inlineButtonOExpediente = new InlineKeyboardButton();
        inlineButtonOExpediente.setText("Otro Expediente");
        inlineButtonOExpediente.setCallbackData("Otro_Expediente");
        inlineKeyboardButtonListOneRow.add(inlineButtonOExpediente);
        InlineKeyboardButton inlineButtonTerminar = new InlineKeyboardButton();
        inlineButtonTerminar.setText("Terminar");
        inlineButtonTerminar.setCallbackData("Terminar");
        inlineKeyboardButtonListOneRow.add(inlineButtonTerminar);
        List<List<InlineKeyboardButton>> rowList = new ArrayList<>();
        rowList.add(inlineKeyboardButtonListOneRow);
        keyboardMarkup.setKeyboard(rowList);
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText("¿Buscar Por?");
        sendMessage.setReplyMarkup(keyboardMarkup);
        return sendMessage;
    }


    public SendMessage sendPersonalMessage(String chat_id, String message) {
        SendMessage sendMessage = new SendMessage();
        sendMessage.setChatId(chat_id);
        sendMessage.setText(message);
        return sendMessage;
    }


}


package com.pj.sijdb.impl;

import com.pj.persistence.entity.Contact;
import com.pj.sijdb.db.AccesoDB;
import com.pj.sijdb.entity.Expediente;
import com.pj.sijdb.util.Query;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ExpedienteImpl {

    public String getFormatFile(String n_unico, int n_incidente, String variable_value) {
        String formatFile = "";
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.getFormatFile;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                formatFile = rs.getString("x_formato");
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        }
        return formatFile;
    }

    public List<Expediente> consultaExpediente(String filtro, int tipo_busqueda, String variable_value, String filtro_especialidad, Contact contact) {
        List<Expediente> list = new ArrayList<Expediente>();
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            Object[] response = createQuery(filtro_especialidad, contact, tipo_busqueda, variable_value);
            String sql = response[0].toString();
            PreparedStatement pstm = cn.prepareStatement(sql);
            filtro = (tipo_busqueda == 6) ? createExpediente(filtro) + "%" : filtro;
            if (Integer.parseInt(response[1].toString()) == 1) {
                pstm.setString(1, filtro);
            } else {
                pstm.setString(1, contact.getDni());
                pstm.setString(2, filtro);
            }
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Expediente expediente = new Expediente();
                expediente.setUnico(rs.getString("unico"));
                expediente.setIncidente(rs.getString("incidente"));
                expediente.setNumero_expediente(rs.getString("NroExp"));
                expediente.setSumilla((rs.getString("sumilla") == null) ? "Sin Observación" : rs.getString("sumilla"));
                expediente.setOrgano(rs.getString("InstanciaActual"));
                expediente.setUbicacion(rs.getString("UbicacionActual"));
                list.add(expediente);
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.out.println(e.getMessage());
        } finally {
            list = (list == null) ? new ArrayList<Expediente>() : list;
            try {
                cn.close();
            } catch (Exception e) {
            }
        }
        return list;
    }

    private Object[] createQuery(String filtro_especialidad, Contact contact, int tipo_busqueda, String variable_value) {
        Object[] response = new Object[2];
        String sql = "";
        int parameters = 1;
        switch (filtro_especialidad) {
            case "Penal":
                sql = (contact.getType().getRestriction().equalsIgnoreCase("No Penal")) ? ((tipo_busqueda == 6) ? Query.searchLawyerQueryByExp : Query.searchLawyerQueryByDNI) : ((tipo_busqueda == 6) ? Query.freeQueryByExp : Query.freeQueryByDNI) + "AND e.c_especialidad IN ('PE')";
                sql += " order by s.f_ingreso desc";
                parameters = (contact.getType().getRestriction().equalsIgnoreCase("No Penal")) ? 2 : 1;
                break;
            case "Civil":
                sql = ((tipo_busqueda == 6) ? Query.freeQueryByExp : Query.freeQueryByDNI) + "AND e.c_especialidad IN ('CI') order by s.f_ingreso desc";
                break;
            case "Laboral":
                sql = ((tipo_busqueda == 6) ? Query.freeQueryByExp : Query.freeQueryByDNI) + "AND e.c_especialidad IN ('LA') order by s.f_ingreso desc";
                break;
            case "Familia":
                sql = ((tipo_busqueda == 6) ? Query.freeQueryByExp : Query.freeQueryByDNI) + "AND e.c_especialidad IN ('FC','FP','FT') order by s.f_ingreso desc";
                break;
            case "Extincion":
                sql = ((tipo_busqueda == 6) ? Query.freeQueryByExp : Query.freeQueryByDNI) + "AND e.c_especialidad IN ('ED') order by s.f_ingreso desc";
                break;
            case "Todos":
                sql = (contact.getType().getRestriction().equalsIgnoreCase("No Penal")) ? ((tipo_busqueda == 6) ? Query.freeSpecialtiesQueryByExp : Query.freeSpecialtiesQueryByDNI) + " UNION " + ((tipo_busqueda == 6) ? Query.searchLawyerQueryByExp : Query.searchLawyerQueryByDNI) : ((tipo_busqueda == 6) ? Query.freeQueryByExp : Query.freeQueryByDNI);
                parameters = (contact.getType().getRestriction().equalsIgnoreCase("No Penal")) ? 2 : 1;
                break;
        }
        sql = Query.convertQuery(sql, variable_value);
        response[0] = sql;
        response[1] = parameters;
        return response;
    }

    /**
     * Dando formato al expediente (Agregando ceros adelante)
     *
     * @param mensaje = Expediente
     * @return = Expediente con formato adecuado para Query
     */
    private String createExpediente(String mensaje) {
        String expediente = "";
        String[] parte = mensaje.split("-");
        for (int i = parte[0].length(); i < 5; i++) {
            expediente += "0";
        }
        if (parte.length == 3) {
            expediente += parte[0] + "-" + parte[1] + "-" + parte[2];
        } else {
            expediente += parte[0] + "-" + parte[1];
        }
        return expediente;
    }

}

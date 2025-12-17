package com.pj.sijdb.impl;

import com.pj.sijdb.db.AccesoDB;
import com.pj.sijdb.entity.Resolucion;
import com.pj.sijdb.util.Query;
import com.pj.util.DownloadAssistant;
import com.pj.util.ftp.FTPCredentials;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ResolucionImpl {

    public List<Resolucion> searchResolucion(String n_unico, int n_incidente, String variable_value) {
        List<Resolucion> list = new ArrayList<>();
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.searchResolucion;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Resolucion resolucion = new Resolucion();
                resolucion.setSumilla(rs.getString("Des_Audiencia"));
                resolucion.setNro_resolucion(rs.getString("Resolucion"));
                resolucion.setFecha_creacion(rs.getTimestamp("Fecha"));
                list.add(resolucion);
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            try {
                cn.close();
            } catch (Exception e) {
                System.out.println(e);
            }
        }

        return list;
    }

    public DownloadAssistant getResolucion(String n_unico, int n_incidente, Timestamp f_descargo, String variable_value) {
        DownloadAssistant downloadAssitant = null;
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.getResolucion;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            pstm.setTimestamp(3, f_descargo);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                downloadAssitant = new DownloadAssistant();
                FTPCredentials ftpCredentials = new FTPCredentials(rs.getString("IP"), rs.getString("Usuario"), rs.getString("Clave"));
                downloadAssitant.setCredentials(ftpCredentials);
                downloadAssitant.setFileName(rs.getString("Archivo"));
                downloadAssitant.setRoute(rs.getString("Ruta"));
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            try {
                cn.close();
            } catch (Exception e) {
                System.out.println(e);
            }
        }
        return downloadAssitant;
    }

}

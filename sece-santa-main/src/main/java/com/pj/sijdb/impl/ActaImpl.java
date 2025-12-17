package com.pj.sijdb.impl;

import com.pj.sijdb.db.AccesoDB;
import com.pj.sijdb.entity.Acta;
import com.pj.sijdb.util.Query;
import com.pj.util.DownloadAssistant;
import com.pj.util.ftp.FTPCredentials;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ActaImpl {

    public DownloadAssistant getOldActa(String n_audiencia, String f_creacion, String variable_value) {
        DownloadAssistant downloadAssitant = null;
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.getOldAct;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_audiencia);
            pstm.setString(2, f_creacion);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                downloadAssitant = new DownloadAssistant();
                FTPCredentials ftpCredentials = new FTPCredentials(rs.getString("IP"), rs.getString("Usuario"), rs.getString("Clave"));
                downloadAssitant.setCredentials(ftpCredentials);
                downloadAssitant.setFileName(rs.getString("Acta"));
                downloadAssitant.setRoute(createRoute(downloadAssitant.getFileName() + " " + n_audiencia));
            }
            rs.close();
            pstm.close();
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            downloadAssitant = (downloadAssitant == null) ? new DownloadAssistant() : downloadAssitant;
            try {
                cn.close();
            } catch (Exception e) {
                System.out.println(e);
            }

        }
        return downloadAssitant;
    }

    public DownloadAssistant getNewActa(String n_unico, String n_incidente, String f_descargo, String variable_value) {
        DownloadAssistant downloadAssitant = null;
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.getNewAct;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setString(2, n_incidente);
            pstm.setString(3, f_descargo);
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
            downloadAssitant = (downloadAssitant == null) ? new DownloadAssistant() : downloadAssitant;
            try {
                cn.close();
            } catch (Exception e) {
                System.out.println(e);
            }

        }
        return downloadAssitant;
    }

    public List<Acta> searchActa(String n_unico, int n_incidente, String variable_value) {
        List<Acta> list = new ArrayList<>();
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.searchActa;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            pstm.setString(3, n_unico);
            pstm.setInt(4, n_incidente);
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Acta acta = new Acta();
                acta.setNaudiencia(rs.getString("NAudiencia"));
                acta.setDes_audiencia(rs.getString("Des_Audiencia"));
                acta.setFecha_creacion(rs.getTimestamp("Fecha"));
                acta.setResolucion(rs.getString("Resolucion"));
                list.add(acta);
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

    private String createRoute(String datos_bd) {
        String anio = datos_bd.substring(0, 4);
        String mes = datos_bd.substring(4, 6);
        int index = datos_bd.indexOf('_');
        String ex = datos_bd.substring(8, index);
        String[] ax = datos_bd.split(" ");
        String ruta = anio + "/" + mes + "/" + ex + "/" + ax[1] + "/";
        return ruta;
    }


}

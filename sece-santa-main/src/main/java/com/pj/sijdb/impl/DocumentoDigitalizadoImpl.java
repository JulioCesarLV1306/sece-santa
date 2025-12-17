package com.pj.sijdb.impl;

import com.pj.sijdb.db.AccesoDB;
import com.pj.sijdb.entity.Documento_Digitalizado;
import com.pj.sijdb.util.Query;
import com.pj.util.DownloadAssistant;
import com.pj.util.ftp.FTPCredentials;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class DocumentoDigitalizadoImpl {

    public List<Documento_Digitalizado> searchDocumento(String n_unico, int n_incidente, String variable_value) {
        List<Documento_Digitalizado> list = new ArrayList<>();
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.searchDocumentoDigitalizado;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            ResultSet rs = pstm.executeQuery();
            while (rs.next()) {
                Documento_Digitalizado dd = new Documento_Digitalizado();
                dd.setFecha_asociacion(rs.getTimestamp("Fecha"));
                dd.setSumilla((rs.getString("sumilla") == null) ? "Sin Sumilla" : rs.getString("sumilla"));
                list.add(dd);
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


    public DownloadAssistant getDocumento(String n_unico, int n_incidente, String variable_value, String fecha_creacion) {
        DownloadAssistant downloadAssitant = null;
        Connection cn = null;
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = Query.getDocumentoDigitalizado;
            sql = Query.convertQuery(sql, variable_value);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            pstm.setString(3, fecha_creacion);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                downloadAssitant = new DownloadAssistant();
                FTPCredentials ftpCredentials = new FTPCredentials(rs.getString("IP"), rs.getString("Usuario"), rs.getString("Clave"));
                downloadAssitant.setCredentials(ftpCredentials);
                downloadAssitant.setFileName(rs.getString("Archivo"));
                downloadAssitant.setRoute(rs.getString("Ruta") + "/");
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

}

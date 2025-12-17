package com.pj.sijdb.impl;

import com.pj.sijdb.db.AccesoDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class EspecialistaImpl {

    public String getEspecialista(String n_unico, int n_incidente, String variable_value) {
        Connection cn = null;
        String espe = "";
        try {
            cn = (variable_value.equals("PostgreSQL")) ? AccesoDB.getConnectionPostgreSQL() : AccesoDB.getConnectionSybase();
            String sql = "SELECT u.x_nom_usuario as Espe FROM asignado_a a "
                    + "INNER JOIN usuario u ON u.c_usuario = a.c_usuario AND u.l_activo = 'S'"
                    + "WHERE a.n_unico = ? and a.n_incidente = ? and a.l_ultimo = 'S' ";
            sql = convertQuery(variable_value, sql);
            PreparedStatement pstm = cn.prepareStatement(sql);
            pstm.setString(1, n_unico);
            pstm.setInt(2, n_incidente);
            ResultSet rs = pstm.executeQuery();
            if (rs.next()) {
                espe = rs.getString("Espe");
            }
            rs.close();
            pstm.close();
        } catch (Exception e2) {
            // TODO: handle exception
        } finally {
            try {
                cn.close();
            } catch (Exception e3) {
                // TODO: handle exception
            }
        }
        return espe;
    }

    private String convertQuery(String variable_value, String sql) {
        if (variable_value.equalsIgnoreCase("Sybase")) {
            sql = sql.replaceAll("FROM ", "FROM DBA.");
            sql = sql.replaceAll("INNER JOIN ", "INNER JOIN DBA.");
        }
        return sql;
    }
}

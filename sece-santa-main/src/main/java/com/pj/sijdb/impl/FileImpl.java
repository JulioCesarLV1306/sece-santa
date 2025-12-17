    package com.pj.sijdb.impl;

    import com.pj.sijdb.db.AccesoDB;
    import com.pj.sijdb.util.FileQuery;
    import com.pj.util.DownloadAssistant;
    import com.pj.util.DownloaderRequest;
    import com.pj.util.FileDownloader;
    import com.pj.util.ftp.FTPCredentials;

    import java.sql.Connection;
    import java.sql.PreparedStatement;
    import java.sql.ResultSet;
    import java.sql.SQLException;
    import java.util.ArrayList;
    import java.util.List;

    public class FileImpl {

        public static List<DownloadAssistant> downloadAllFiles(DownloaderRequest request) {
            Connection cn = null;
            List<DownloadAssistant> list = new ArrayList<>();
            try {
                cn = AccesoDB.getConnectionSybase();
                String sql = createQuery(request.getFileDownloader());
                PreparedStatement pstm = cn.prepareStatement(sql);
                pstm = prepareQuery(pstm, sql, request.getN_unico(), request.getN_incidente());
                ResultSet rs = pstm.executeQuery();
                while (rs.next()) {
                    DownloadAssistant downloadAssitant = new DownloadAssistant();
                    downloadAssitant.setFileType(rs.getString("Tipo_Archivo"));
                    downloadAssitant.setRoute(rs.getString("Ruta"));
                    downloadAssitant.setFileName(rs.getString("Archivo"));
                    FTPCredentials ftpCredentials = new FTPCredentials(rs.getString("IP"), rs.getString("Usuario"), rs.getString("Clave"));
                    downloadAssitant.setCredentials(ftpCredentials);
                    downloadAssitant.setLocal_route(request.getRoute());
                    downloadAssitant.setCertificate(request.isCertificate());
                    downloadAssitant.setKey(request.getKey());
                    list.add(downloadAssitant);
                }
                rs.close();
                pstm.close();
            } catch (Exception e) {
                System.out.println(e);
                list = (list == null) ? new ArrayList<>() : list;
            } finally {
                try {
                    cn.close();
                } catch (Exception e) {

                }
            }
            return list;
        }

        private static String createQuery(FileDownloader fileDownloader) {
            String sql = "";
            if (fileDownloader.isActa()) {
                sql += FileQuery.acta;
            }
            if (fileDownloader.isResolucion()) {
                sql += (sql.isEmpty()) ? FileQuery.resolucion : " UNION " + FileQuery.resolucion;
            }
            if (fileDownloader.isNota()) {
                sql += (sql.isEmpty()) ? FileQuery.nota : " UNION " + FileQuery.nota;
            }
            if (fileDownloader.isDigitalizado()) {
                sql += (sql.isEmpty()) ? FileQuery.digitalizado : " UNION " + FileQuery.digitalizado;
            }
            sql += " order by Fecha desc";
            System.out.println(sql);
            return sql;
        }

        private static PreparedStatement prepareQuery(PreparedStatement pstm, String sql, String n_unico, int n_incidente) {
            try {
                for (int i = 1; i <= sql.chars().filter(ch -> ch == '?').count(); i++) {
                    if (i % 2 == 0) {
                        pstm.setInt(i, n_incidente);
                    } else {
                        pstm.setString(i, n_unico);
                    }
                }
            } catch (SQLException sqlException) {
                System.out.println(sqlException);
            }
            return pstm;
        }
    }

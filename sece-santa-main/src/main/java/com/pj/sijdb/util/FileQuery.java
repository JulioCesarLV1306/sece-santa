    package com.pj.sijdb.util;

    public class FileQuery {

        private FileQuery() {
        }

        public static final String acta = "SELECT 'AA' as Tipo_archivo, SUBSTRING(a.x_file_acta,1,4) + '/' + SUBSTRING(a.x_file_acta,5,2) + '/' + SUBSTRING(a.x_file_acta,9,CHARINDEX ('_',a.x_file_acta) - 9)+'/'+ convert(varchar(12), a.n_audiencia)+'/' as Ruta, " +
                "a.x_file_acta as Archivo, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP, a.f_creacion as Fecha " +
                "FROM  DBA.audiencia_programacion ah  " +
                "INNER JOIN DBA.audiencia a ON ah.n_sala = a.n_sala AND ah.c_audiencia = a.c_audiencia AND ah.n_programacion = a.n_programacion  AND a.l_activo = 'S' AND a.f_resolucionEditor IS NULL  " +
                "INNER JOIN DBA.servidor_ftp ftp ON ftp.c_sede = a.c_sede_ftp AND ftp.n_item = a.n_item and a.n_correlativo_ftp = ftp.n_correlativo_ftp " +
                "WHERE ah.n_unico = ? AND ah.n_incidente = ? AND ah.l_activo = 'S'  " +
                "UNION " +
                "SELECT 'AN' as Tipo_Archivo, x_ruta_ftp as Ruta, x_nombre_pdf as Archivo, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP, h.f_resolucion_editor as Fecha " +
                "FROM DBA.historia h   " +
                "INNER JOIN DBA.acto_procesal ap ON ap.c_acto_procesal = h.c_acto_procesal AND ap.c_acto_procesal IN (SELECT c_acto_procesal FROM dba.acto_procesal WHERE l_activo = 'S' and l_audiencia = 'S')  " +
                "INNER JOIN DBA.resolucion_editor re ON re.n_unico = h.n_unico AND re.n_incidente = h.n_incidente AND re.f_descargo = h.f_resolucion_editor AND re.l_ind_pdf = 'S' " +
                "INNER JOIN DBA.servidor_ftp ftp ON ftp.c_sede = re.c_sede_ftp AND ftp.n_item = re.n_item and re.n_correlativo_ftp = ftp.n_correlativo_ftp " +
                "WHERE h.n_unico = ? AND h.n_incidente = ? AND h.l_visualizacion = 'S'  AND h.f_resolucion_editor IS NOT NULL AND h.l_visualizacion = 'S' ";

        public static final String resolucion = "SELECT 'R' as Tipo_Archivo,x_ruta_ftp as Ruta, x_nombre_pdf as Archivo, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP, h.f_resolucion_editor as Fecha " +
                "FROM dba.historia h  " +
                "INNER JOIN DBA.acto_procesal ap ON ap.c_acto_procesal = h.c_acto_procesal AND ap.c_acto_procesal IN (SELECT c_acto_procesal FROM dba.acto_procesal WHERE l_activo = 'S' and l_audiencia != 'S' OR l_ind_nota != 'S')  " +
                "INNER JOIN DBA.resolucion_editor re ON re.n_unico = h.n_unico AND re.n_incidente = h.n_incidente AND re.f_descargo = h.f_resolucion_editor AND re.l_ind_pdf = 'S' " +
                "INNER JOIN DBA.servidor_ftp ftp ON ftp.c_sede = re.c_sede_ftp AND ftp.n_item = re.n_item and re.n_correlativo_ftp = ftp.n_correlativo_ftp " +
                "WHERE  h.n_unico = ? AND h.n_incidente = ? AND h.l_visualizacion = 'S'  AND h.f_resolucion_editor IS NOT NULL AND h.l_visualizacion = 'S' ";

        public static final String nota = "SELECT 'N' as Tipo_Archivo,x_ruta_ftp as Ruta, x_nombre_pdf as Archivo, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP, h.f_resolucion_editor as Fecha " +
                "FROM dba.historia h  " +
                "INNER JOIN DBA.acto_procesal ap ON ap.c_acto_procesal = h.c_acto_procesal AND ap.c_acto_procesal IN (SELECT c_acto_procesal FROM dba.acto_procesal WHERE l_activo = 'S' and  l_ind_nota = 'S')  " +
                "INNER JOIN DBA.resolucion_editor re ON re.n_unico = h.n_unico AND re.n_incidente = h.n_incidente AND re.f_descargo = h.f_resolucion_editor AND re.l_ind_pdf = 'S' " +
                "INNER JOIN DBA.servidor_ftp ftp ON ftp.c_sede = re.c_sede_ftp AND ftp.n_item = re.n_item and re.n_correlativo_ftp = ftp.n_correlativo_ftp " +
                "WHERE  h.n_unico = ? AND h.n_incidente = ? AND h.l_visualizacion = 'S'  AND h.f_resolucion_editor IS NOT NULL AND h.l_visualizacion = 'S'  ";

        public static final String digitalizado = "SELECT 'DD' as Tipo_Archivo,dd.x_ruta_archivo + '/' as Ruta, dd.x_nombre_archivo as Archivo,  ftp.c_usuario as Usuario,ftp.c_clave as Clave, ftp.x_ip as IP,  dde.f_asociacion as Fecha FROM DBA.escrito  s " +
                "INNER JOIN DBA.documento_digital_escrito dde ON s.n_sec_digitalizacion=dde.n_sec_ingreso AND s.n_ano_ingreso=dde.n_ano_ingreso AND dde.x_motivo_anulacion IS NULL " +
                "INNER JOIN DBA.documento_digital dd ON dde.n_documento = dd.n_documento AND dde.c_sede = dd.c_sede " +
                "INNER JOIN DBA.servidor_ftp ftp ON  ftp.c_sede = dd.c_sede_ftp AND ftp.n_correlativo_ftp = dd.n_correlativo_ftp " +
                "WHERE s.n_unico = ? AND s.n_incidente = ? AND s.l_estado IS NULL AND s.x_anulacion IS NULL ";
    }

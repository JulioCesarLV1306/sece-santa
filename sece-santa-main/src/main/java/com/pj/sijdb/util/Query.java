package com.pj.sijdb.util;

public class Query {

    private Query() {

    }

    public static final String freeQueryByExp = "SELECT e.n_unico as unico, e.n_incidente as incidente, e.x_formato as NroExp, e.x_sumilla as sumilla," +
            "    i.x_nom_instancia as InstanciaActual, ue.x_desc_ubicacion as UbicacionActual, s.f_ingreso as FIngreso, e.c_especialidad " +
            "FROM expediente e " +
            "INNER JOIN instancia_expediente s ON s.n_unico = e.n_unico AND s.n_incidente = e.n_incidente AND s.l_ultimo = 'S' " +
            "INNER JOIN instancia i ON s.c_instancia = i.c_instancia " +
            "INNER JOIN expediente_ubicacion eu ON eu.n_incidente = e.n_incidente AND eu.n_unico = e.n_unico AND eu.l_ultimo = 'S' " +
            "INNER JOIN ubicacion_expediente ue ON eu.c_ubicacion = ue.c_ubicacion " +
            "WHERE e.c_cod_visualiza = 'S' AND (e.c_cod_medida_cautelar IS NULL OR e.c_incidente = '458') AND e.l_anulado = 'N' " +
            "AND e.x_formato like ? ";

    public static final String freeSpecialtiesQueryByExp = "SELECT e.n_unico as unico, e.n_incidente as incidente, e.x_formato as NroExp, e.x_sumilla as sumilla," +
            "    i.x_nom_instancia as InstanciaActual, ue.x_desc_ubicacion as UbicacionActual, s.f_ingreso as FIngreso, e.c_especialidad " +
            "FROM expediente e " +
            "INNER JOIN instancia_expediente s ON s.n_unico = e.n_unico AND s.n_incidente = e.n_incidente AND s.l_ultimo = 'S' " +
            "INNER JOIN instancia i ON s.c_instancia = i.c_instancia " +
            "INNER JOIN expediente_ubicacion eu ON eu.n_incidente = e.n_incidente AND eu.n_unico = e.n_unico AND eu.l_ultimo = 'S' " +
            "INNER JOIN ubicacion_expediente ue ON eu.c_ubicacion = ue.c_ubicacion " +
            "WHERE e.c_cod_visualiza = 'S' AND (e.c_cod_medida_cautelar IS NULL OR e.c_incidente = '458') AND e.c_especialidad NOT IN  ('PE','ED') AND e.l_anulado = 'N' " +
            "AND e.x_formato like ? ";

    public static final String searchLawyerQueryByExp = "SELECT e.n_unico as unico, e.n_incidente as incidente, e.x_formato as NroExp, e.x_sumilla as sumilla, " +
            "i.x_nom_instancia as InstanciaActual, ue.x_desc_ubicacion as UbicacionActual, s.f_ingreso as FIngreso, e.c_especialidad " +
            "FROM expediente e " +
            "INNER JOIN instancia_expediente s ON s.n_unico = e.n_unico AND s.n_incidente = e.n_incidente AND s.l_ultimo = 'S' " +
            "INNER JOIN instancia i ON s.c_instancia = i.c_instancia " +
            "INNER JOIN expediente_ubicacion eu ON eu.n_incidente = e.n_incidente AND eu.n_unico = e.n_unico AND eu.l_ultimo = 'S' " +
            "INNER JOIN ubicacion_expediente ue ON eu.c_ubicacion = ue.c_ubicacion " +
            "INNER JOIN parte par ON  par.n_unico = e.n_unico and par.n_incidente = e.n_incidente AND par.x_doc_id = ? AND par.l_tipo_parte = 'ABG'  " +
            "WHERE e.c_cod_visualiza = 'S' AND (e.c_cod_medida_cautelar IS NULL OR e.c_incidente = '458')  AND e.c_especialidad IN  ('PE','ED') AND e.l_anulado = 'N' " +
            "AND e.x_formato like ?";

    public static final String freeQueryByDNI = "SELECT e.n_unico as unico, e.n_incidente as incidente, e.x_formato as NroExp, e.x_sumilla as sumilla, " +
            "  i.x_nom_instancia as InstanciaActual, ue.x_desc_ubicacion as UbicacionActual, s.f_ingreso as FIngreso, e.c_especialidad " +
            "FROM expediente e " +
            "INNER JOIN instancia_expediente s ON s.n_unico = e.n_unico AND s.n_incidente = e.n_incidente AND s.l_ultimo = 'S' " +
            "INNER JOIN instancia i ON s.c_instancia = i.c_instancia " +
            "INNER JOIN expediente_ubicacion eu ON eu.n_incidente = e.n_incidente AND eu.n_unico = e.n_unico AND eu.l_ultimo = 'S' " +
            "INNER JOIN ubicacion_expediente ue ON eu.c_ubicacion = ue.c_ubicacion " +
            "INNER JOIN parte parte ON parte.n_unico = e.n_unico AND parte.n_incidente = e.n_incidente AND  parte.l_activo = 'S' AND parte.x_doc_id = ? AND parte.l_tipo_parte IN ('INC','IMP','DDO') " +
            "WHERE e.c_cod_visualiza = 'S' AND (e.c_cod_medida_cautelar IS NULL OR e.c_incidente = '458') AND e.l_anulado = 'N' ";

    public static final String freeSpecialtiesQueryByDNI = "SELECT e.n_unico as unico, e.n_incidente as incidente, e.x_formato as NroExp, e.x_sumilla as sumilla, " +
            "i.x_nom_instancia as InstanciaActual, ue.x_desc_ubicacion as UbicacionActual, s.f_ingreso as FIngreso, e.c_especialidad " +
            "FROM expediente e " +
            "INNER JOIN instancia_expediente s ON s.n_unico = e.n_unico AND s.n_incidente = e.n_incidente AND s.l_ultimo = 'S' " +
            "INNER JOIN instancia i ON s.c_instancia = i.c_instancia " +
            "INNER JOIN expediente_ubicacion eu ON eu.n_incidente = e.n_incidente AND eu.n_unico = e.n_unico AND eu.l_ultimo = 'S' " +
            "INNER JOIN ubicacion_expediente ue ON eu.c_ubicacion = ue.c_ubicacion " +
            "INNER JOIN parte parte ON parte.n_unico = e.n_unico AND parte.n_incidente = e.n_incidente AND  parte.l_activo = 'S' AND parte.x_doc_id = '32990195' AND parte.l_tipo_parte IN ('INC','IMP','DDO') " +
            "WHERE e.c_cod_visualiza = 'S' AND (e.c_cod_medida_cautelar IS NULL OR e.c_incidente = '458') AND e.c_especialidad NOT IN  ('PE','ED') AND e.l_anulado = 'N' ";
    public static final String searchLawyerQueryByDNI = "SELECT e.n_unico as unico, e.n_incidente as incidente, e.x_formato as NroExp, e.x_sumilla as sumilla, " +
            "i.x_nom_instancia as InstanciaActual, ue.x_desc_ubicacion as UbicacionActual, s.f_ingreso as FIngreso, e.c_especialidad " +
            "FROM expediente e " +
            "INNER JOIN instancia_expediente s ON s.n_unico = e.n_unico AND s.n_incidente = e.n_incidente AND s.l_ultimo = 'S' " +
            "INNER JOIN instancia i ON s.c_instancia = i.c_instancia " +
            "INNER JOIN expediente_ubicacion eu ON eu.n_incidente = e.n_incidente AND eu.n_unico = e.n_unico AND eu.l_ultimo = 'S'  " +
            "INNER JOIN ubicacion_expediente ue ON eu.c_ubicacion = ue.c_ubicacion " +
            "INNER JOIN parte par ON  par.n_unico = e.n_unico and par.n_incidente = e.n_incidente AND par.x_doc_id = ? AND par.l_tipo_parte = 'ABG' AND par.l_activo = 'S'  " +
            "WHERE e.c_cod_visualiza = 'S' AND (e.c_cod_medida_cautelar IS NULL OR e.c_incidente = '458')  AND e.c_especialidad IN  ('PE','ED') AND e.l_anulado = 'N' " +
            "AND EXISTS(SELECT * " +
            "FROM parte parte " +
            "WHERE parte.x_doc_id = ? AND parte.l_tipo_parte IN ('INC','IMP','DDO') and parte.n_unico = e.n_unico AND parte.n_incidente = e.n_incidente AND parte.l_activo = 'S') ";


    public static final String searchActa = " SELECT a.n_audiencia as NAudiencia, a.x_desc_audiencia || ' :' ||  ae.x_desc_estado  as Des_Audiencia, a.f_creacion as Fecha, '-' as Resolucion " +
            "FROM  audiencia_programacion ah " +
            "INNER JOIN audiencia a ON ah.n_sala = a.n_sala AND ah.c_audiencia = a.c_audiencia AND ah.n_programacion = a.n_programacion  AND a.l_activo = 'S' AND a.f_resolucionEditor IS NULL " +
            "LEFT JOIN audiencia_estado ae on a.c_situacion = ae.c_estado " +
            "WHERE ah.n_unico = ? AND ah.n_incidente = ? AND ah.l_activo = 'S' " +
            "UNION " +
            "SELECT 0 as NAudiencia, h.x_sumilla as Des_Audiencia, h.f_resolucion_editor as Fecha, h.x_resolucion as Resolucion " +
            "FROM historia h " +
            "WHERE h.n_unico = ? AND h.n_incidente = ? AND h.l_visualizacion = 'S' AND h.c_acto_procesal = '06C' AND h.f_resolucion_editor IS NOT NULL AND h.l_visualizacion = 'S'" +
            "order by Fecha desc";

    public static final String getOldAct = "SELECT a.x_file_acta as Acta, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP  FROM audiencia a " +
            "INNER JOIN servidor_ftp ftp ON ftp.c_sede = a.c_sede_ftp AND ftp.n_item = a.n_item AND a.n_correlativo_ftp = ftp.n_correlativo_ftp " +
            "where a.n_audiencia = ? AND a.f_creacion = ? ";

    public static final String getNewAct = "SELECT x_ruta_ftp as Ruta, x_nombre_pdf as Archivo, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP " +
            "FROM resolucion_editor re " +
            "INNER JOIN servidor_ftp ftp ON ftp.c_sede = re.c_sede_ftp AND ftp.n_item = re.n_item AND re.n_correlativo_ftp = ftp.n_correlativo_ftp " +
            "WHERE n_unico = ? AND n_incidente = ? AND c_acto_procesal = '06C' AND f_descargo = ? AND l_ind_pdf = 'S'";


    public static final String searchResolucion = "SELECT h.x_sumilla as Des_Audiencia, h.f_resolucion_editor as Fecha, h.x_resolucion as Resolucion " +
            "FROM historia h " +
            "WHERE h.n_unico = ? AND h.n_incidente = ? AND h.l_visualizacion = 'S' AND h.c_acto_procesal != '06C' AND h.f_resolucion_editor IS NOT NULL AND h.l_visualizacion = 'S' " +
            "ORDER BY Fecha DESC ";

    public static final String getResolucion = "SELECT x_ruta_ftp as Ruta, x_nombre_pdf as Archivo, ftp.c_usuario  as Usuario , ftp.c_clave as Clave, ftp.x_ip as IP " +
            "FROM resolucion_editor re  " +
            "INNER JOIN servidor_ftp ftp ON ftp.c_sede = re.c_sede_ftp AND ftp.n_item = re.n_item AND re.n_correlativo_ftp = ftp.n_correlativo_ftp " +
            "WHERE n_unico = ? AND n_incidente = ? AND c_acto_procesal != '06C' AND f_descargo = ? AND l_ind_pdf = 'S' ";


    public static final String searchDocumentoDigitalizado = "SELECT dde.f_asociacion as Fecha, s.x_sumilla as Sumilla " +
            "FROM documento_digital_escrito dde " +
            "LEFT JOIN escrito s ON s.n_sec_digitalizacion=dde.n_sec_ingreso AND s.n_ano_ingreso=dde.n_ano_ingreso " +
            "WHERE dde.n_unico = ? AND dde.n_incidente = ? AND (s.x_sumilla not like '%LEVANTAMIENTO%' OR s.x_sumilla IS NULL) " +
            "order by dde.f_asociacion desc";

    public static final String getDocumentoDigitalizado = "SELECT  dd.x_nombre_archivo as Archivo, dd.x_ruta_archivo as Ruta, ftp.c_usuario as Usuario, ftp.x_ip as IP, ftp.c_clave as Clave " +
            "FROM documento_digital_escrito dde " +
            "INNER JOIN documento_digital dd ON dde.n_documento = dd.n_documento AND dde.c_sede = dd.c_sede " +
            "LEFT JOIN servidor_ftp ftp ON  ftp.c_sede = dd.c_sede_ftp AND ftp.n_correlativo_ftp = dd.n_correlativo_ftp " +
            "WHERE dde.n_unico = ? AND dde.n_incidente = ? AND dde.f_asociacion = ? " +
            "order by dde.f_asociacion desc";

    public static final String getFormatFile = "SELECT x_formato " +
            "FROM expediente " +
            "WHERE n_unico = ? AND n_incidente = ? ";

    public static String convertQuery(String sql, String variable_value) {
        if (variable_value.equalsIgnoreCase("Sybase")) {
            sql = sql.replaceAll("FROM ", "FROM DBA.");
            sql = sql.replaceAll("INNER JOIN ", "INNER JOIN DBA.");
            sql = sql.replaceAll("LEFT JOIN ", "LEFT JOIN DBA.");
            sql = sql.replace("||", "+");
        }
        System.out.println(sql);
        return sql;
    }
}

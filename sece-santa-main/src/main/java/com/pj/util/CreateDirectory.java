    package com.pj.util;

    import java.io.IOException;
    import java.nio.file.Files;
    import java.nio.file.Path;
    import java.nio.file.Paths;

    public class CreateDirectory {

        private CreateDirectory() {
        }

        public static boolean create(String contact_id, String type_document, DownloadAssistant downloadAssitant) {
            boolean flag = false;
            java.util.Date date = new java.util.Date();
            java.sql.Date sqlDate = new java.sql.Date(date.getTime());
            String route = "D:\\Temporal_PDF\\" + contact_id + "\\" + sqlDate.toString() + "\\" + type_document;
            try {
                Path path = Paths.get(route);
                if (!Files.exists(path)) {
                    Files.createDirectories(path);
                }
                downloadAssitant.setLocal_route(route + "\\");
                flag = true;
            } catch (IOException e) {
                e.printStackTrace();
            }
            return flag;
        }
    }

    package com.pj.util.ftp;

    import com.pj.sijdb.enums.EProcessStatus;
    import com.pj.util.ConvertDocument;
    import com.pj.util.DownloadAssistant;
    import com.pj.util.Memory;
    import com.pj.util.TrackingResponse;
    import org.apache.commons.io.IOUtils;
    import org.apache.commons.net.ftp.FTP;
    import org.apache.commons.net.ftp.FTPClient;

    import java.io.File;
    import java.io.FileOutputStream;
    import java.io.IOException;
    import java.io.InputStream;
    import java.nio.file.Path;
    import java.nio.file.Paths;
    import java.util.ArrayList;
    import java.util.List;

    public class FTPDownload {
        private FTPDownload() {
        }

        private static FTPClient connectFTP(FTPCredentials credentials) {
            FTPClient ftpClient = null;
            try {
                ftpClient = new FTPClient();
                ftpClient.connect(credentials.getIp(), 21);
                ftpClient.login(credentials.getUser(), credentials.getPass());
                ftpClient.enterLocalPassiveMode();

            } catch (IOException e) {
                ftpClient = null;
            }
            return ftpClient;
        }

        public static DownloadAssistant download(DownloadAssistant assistant) {

            FTPClient ftpClient = new FTPClient();
            File f = null;
            String nuevo_nombre = "";
            try {
                ftpClient = connectFTP(assistant.getCredentials());
                ftpClient.setFileType(FTP.BINARY_FILE_TYPE);
                InputStream is = ftpClient.retrieveFileStream(assistant.getRoute() + assistant.getFileName());
                final File tempFile = new File(assistant.getLocal_route() + assistant.getFileName());
                if (tempFile.exists()) {
                    tempFile.delete();
                } else {
                    tempFile.createNewFile();
                }
                try (FileOutputStream out = new FileOutputStream(tempFile)) {
                    IOUtils.copy(is, out);
                }
                String extension = assistant.getFileName().substring(assistant.getFileName().lastIndexOf('.') + 1);
                if (!extension.equals("pdf")) {
                    nuevo_nombre = assistant.getFileName().substring(0, assistant.getFileName().lastIndexOf('.'));
                    nuevo_nombre += ".pdf";
                    f = new File(assistant.getLocal_route() + nuevo_nombre);
                    ConvertDocument.docToPdf(tempFile, f);
                } else {
                    nuevo_nombre = assistant.getFileName();
                }
                assistant.setNew_file_name(nuevo_nombre.substring(0, nuevo_nombre.indexOf('.')) + "_[F]" + ".pdf");
                Path destFile = Paths.get(
                        assistant.getLocal_route() + nuevo_nombre.substring(0, nuevo_nombre.indexOf('.')) + "_[F]" + ".pdf");
                ConvertDocument.sign(assistant.getLocal_route(), nuevo_nombre.substring(0, nuevo_nombre.indexOf('.')), destFile,
                        "D:\\psanta\\jsf\\resource\\images\\logo.png");

            } catch (Exception e) {
                System.out.println(e);
            }
            return assistant;
        }

        public static List<String> downloadFiles(List<DownloadAssistant> assistants) {
            List<String> list = new ArrayList<>();
            int count = 1;
            for (DownloadAssistant assistant : assistants) {
                TrackingResponse trackingResponse = new TrackingResponse(count, assistants.size(), EProcessStatus.Downloading);
                Memory.put(assistant.getKey(), trackingResponse);
                DownloadAssistant assis = download(assistant);
                String file = assis.getLocal_route() + assis.getNew_file_name();
                if (file.indexOf("null") == -1) {
                    list.add(file);
                }
                count++;
            }

            return list;
        }

    }

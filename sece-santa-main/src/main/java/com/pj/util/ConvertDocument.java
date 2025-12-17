package com.pj.util;

import com.artofsolving.jodconverter.DocumentConverter;
import com.artofsolving.jodconverter.openoffice.connection.OpenOfficeConnection;
import com.artofsolving.jodconverter.openoffice.connection.SocketOpenOfficeConnection;
import com.artofsolving.jodconverter.openoffice.converter.OpenOfficeDocumentConverter;
import com.itextpdf.text.BadElementException;
import com.itextpdf.text.Document;
import com.itextpdf.text.DocumentException;
import com.itextpdf.text.Image;
import com.itextpdf.text.pdf.*;

import java.io.*;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ConvertDocument {
    private ConvertDocument() {
    }


    public static File docToPdf(File in, File out) {
        File f = null;
        try {
            OpenOfficeConnection connection = new SocketOpenOfficeConnection(8100);
            connection.connect();
            // convert
            DocumentConverter converter = new OpenOfficeDocumentConverter(connection);
            converter.convert(in, out);
            // close the connection
            connection.disconnect();
            in.delete();

        } catch (Exception e) {
            System.out.println(e);
        }
        return f;
    }

    public static void sign(String ruta, String original, Path destFile, String logo) {
        PdfReader reader = null;
        try {
            reader = new PdfReader(ruta + "\\" + original + ".pdf");
        } catch (IOException e) {
            e.printStackTrace();
        }

        PdfStamper stamp = null;
        try {
            stamp = new PdfStamper(reader, new FileOutputStream(destFile.toString()));
        } catch (FileNotFoundException e) {
            e.printStackTrace();
        } catch (DocumentException e) {
            e.printStackTrace();
        } catch (IOException e) {
            e.printStackTrace();
        }
        for (int i = 1; i <= reader.getNumberOfPages(); i++) {
            PdfContentByte cb = stamp.getUnderContent(i);
            Image image = null;
            try {
                image = Image.getInstance(logo);
            } catch (BadElementException e) {
                e.printStackTrace();
            } catch (MalformedURLException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            image.setAbsolutePosition(435, 781);
            image.scalePercent(18);
            BaseFont bf = null;
            try {
                bf = BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
            } catch (DocumentException e) {
                e.printStackTrace();
            } catch (IOException e) {
                e.printStackTrace();
            }
            Date fecha = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat sdfh = new SimpleDateFormat("hh:mm:ss");
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.setTextMatrix(475, 808);
            cb.showText("Este documento es copia fiel");
            cb.endText();
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.setTextMatrix(475, 800);
            cb.showText("del Sistema de Expedientes SIJ");
            cb.endText();
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.setTextMatrix(475, 792);
            cb.showText("Fecha :" + sdf.format(fecha));
            cb.endText();
            cb.beginText();
            cb.setFontAndSize(bf, 7);
            cb.setTextMatrix(475, 784);
            cb.showText("Hora :" + sdfh.format(fecha));
            cb.endText();
            try {
                cb.addImage(image, false);
            } catch (DocumentException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }
        }
        // Cierro el stamper y se crea el archivo.
        try {
            stamp.close();
            reader.close();
        } catch (DocumentException e) {
            System.out.println(e);
        } catch (IOException e) {
            System.out.println(e);
        }
    }


    public static boolean mergeFiles(List<String> files, String route, String fileName) {
        boolean flag = false;

        try {
            OutputStream outputStream = new FileOutputStream(route + fileName);
            PdfReader reader = new PdfReader(new FileInputStream(files.get(0)));
            Document document = new Document(reader.getPageSizeWithRotation(1));
            PdfCopy cp = new PdfCopy(document, outputStream);
            document.open();
            for (String file : files) {
                PdfReader r = new PdfReader(new FileInputStream(file));
                for (int k = 1; k <= r.getNumberOfPages(); ++k) {
                    cp.addPage(cp.getImportedPage(r, k));
                }
                cp.freeReader(r);
            }
            cp.close();
            document.close();
            deleteFiles(files);
            flag = true;
        } catch (Exception e) {
            System.out.println(e);
        }
        return flag;
    }

    public static void deleteFiles(List<String> files) {
        try {
            for (String file : files) {
                File f = new File(file);
                if (f.exists()) {
                    f.delete();
                }
            }

        } catch (Exception e) {
            System.out.println(e);
        }
    }

}

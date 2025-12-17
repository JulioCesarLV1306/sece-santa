package com.pj.util;

import com.pj.util.ftp.FTPCredentials;
import lombok.Data;

@Data

public class DownloadAssistant {
    private String fileType;
    private String route;
    private String fileName;
    private FTPCredentials credentials;

    private String local_route;
    private String new_file_name;

    private boolean certificate;
    private String key;
    private boolean all;

    public DownloadAssistant() {

    }

    public DownloadAssistant(String local_route, String new_file_name) {
        this.local_route = local_route;
        this.new_file_name = new_file_name;
    }
}

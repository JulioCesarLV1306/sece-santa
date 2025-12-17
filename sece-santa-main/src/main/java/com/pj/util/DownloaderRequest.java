package com.pj.util;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DownloaderRequest {

    private String n_unico;
    private int n_incidente;
    private FileDownloader fileDownloader;
    private boolean certificate;
    private String route;
    private String key;

}

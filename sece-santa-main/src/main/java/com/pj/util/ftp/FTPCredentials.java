package com.pj.util.ftp;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class FTPCredentials {
    private String ip;
    private String user;
    private String pass;
}

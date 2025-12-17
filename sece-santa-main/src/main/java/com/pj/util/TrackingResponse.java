package com.pj.util;

import com.pj.sijdb.enums.EProcessStatus;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TrackingResponse {
    private int workedFiles;
    private int totalFiles;
    private EProcessStatus eProcessStatus;
}

package com.yugo.admin.dto.route;


import lombok.Data;

@Data
public class ImportResult {
    private int successCount;
    private int errorCount;

    public ImportResult(int successCount, int errorCount) {
        this.successCount = successCount;
        this.errorCount = errorCount;
    }
}

package id.sch.smktanjungpriok2.kesiswaan.model.importdata;

import java.util.ArrayList;
import java.util.List;

/**
 * Kontainer hasil pratinjau verifikasi import data Excel sebelum eksekusi ke database.
 */
public class ImportPreviewResult<T> {

    private final List<T> rows = new ArrayList<>();
    private int totalRows = 0;
    private int validCount = 0;
    private int duplicateCount = 0;
    private int errorCount = 0;

    public void addRow(T row, ImportStatus status) {
        rows.add(row);
        totalRows++;
        switch (status) {
            case VALID -> validCount++;
            case DUPLICATE -> duplicateCount++;
            case ERROR -> errorCount++;
        }
    }

    public List<T> getRows() {
        return rows;
    }

    public int getTotalRows() {
        return totalRows;
    }

    public int getValidCount() {
        return validCount;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public int getErrorCount() {
        return errorCount;
    }

    public boolean canProceed(boolean allowDuplicates) {
        if (allowDuplicates) {
            return (validCount + duplicateCount) > 0;
        }
        return validCount > 0;
    }
}

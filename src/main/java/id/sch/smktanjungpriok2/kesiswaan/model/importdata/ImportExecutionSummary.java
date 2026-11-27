package id.sch.smktanjungpriok2.kesiswaan.model.importdata;

/**
 * Ringkasan hasil eksekusi import data ke dalam database.
 */
public class ImportExecutionSummary {

    private int insertedCount = 0;
    private int updatedCount = 0;
    private int skippedCount = 0;
    private int userAccountsCreated = 0;
    private boolean success = true;
    private String errorMessage;

    public int getInsertedCount() {
        return insertedCount;
    }

    public void incrementInserted() {
        this.insertedCount++;
    }

    public int getUpdatedCount() {
        return updatedCount;
    }

    public void incrementUpdated() {
        this.updatedCount++;
    }

    public int getSkippedCount() {
        return skippedCount;
    }

    public void incrementSkipped() {
        this.skippedCount++;
    }

    public int getUserAccountsCreated() {
        return userAccountsCreated;
    }

    public void incrementUserAccounts() {
        this.userAccountsCreated++;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public int getTotalProcessed() {
        return insertedCount + updatedCount;
    }
}

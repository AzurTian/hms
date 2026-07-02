package org.azurtian.hms.file.domain;

import com.baomidou.mybatisplus.annotation.TableName;
import org.azurtian.hms.common.enums.ImportJobStatus;
import org.azurtian.hms.framework.persistence.BaseEntity;

/**
 * Import or export execution result kept for operator review.
 */
@TableName("import_export_job")
public class ImportExportJob extends BaseEntity {
    private String jobType;
    private Long actorId;
    private String fileName;
    private ImportJobStatus status = ImportJobStatus.PENDING;
    private int successCount;
    private int failureCount;
    private String resultFilePath;
    private String errorDetails;

    public String getJobType() { return jobType; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public Long getActorId() { return actorId; }
    public void setActorId(Long actorId) { this.actorId = actorId; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public ImportJobStatus getStatus() { return status; }
    public void setStatus(ImportJobStatus status) { this.status = status; }
    public int getSuccessCount() { return successCount; }
    public void setSuccessCount(int successCount) { this.successCount = successCount; }
    public int getFailureCount() { return failureCount; }
    public void setFailureCount(int failureCount) { this.failureCount = failureCount; }
    public String getResultFilePath() { return resultFilePath; }
    public void setResultFilePath(String resultFilePath) { this.resultFilePath = resultFilePath; }
    public String getErrorDetails() { return errorDetails; }
    public void setErrorDetails(String errorDetails) { this.errorDetails = errorDetails; }
}

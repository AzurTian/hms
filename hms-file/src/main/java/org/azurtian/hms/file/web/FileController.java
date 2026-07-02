package org.azurtian.hms.file.web;

import org.azurtian.hms.common.api.ApiResponse;
import org.azurtian.hms.file.repo.ImportExportJobRepository;
import org.azurtian.hms.file.service.ExcelService;
import org.azurtian.hms.file.service.LocalFileStorageService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * File-template, import, export, and job-history APIs.
 */
@RestController
@RequestMapping("/api/files")
@Tag(name = "Import Export", description = "Excel template, import, export, and file job APIs")
public class FileController {
    private static final MediaType XLSX = MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    private final ExcelService excelService;
    private final LocalFileStorageService storageService;
    private final ImportExportJobRepository jobs;

    public FileController(ExcelService excelService, LocalFileStorageService storageService, ImportExportJobRepository jobs) {
        this.excelService = excelService;
        this.storageService = storageService;
        this.jobs = jobs;
    }

    @GetMapping("/templates/rooms")
    @Operation(summary = "Download room import template", description = "Returns the Excel template for room imports.")
    public ResponseEntity<byte[]> roomTemplate() throws IOException {
        return xlsx("room-import-template.xlsx", excelService.roomTemplate());
    }

    @GetMapping("/templates/staff")
    @Operation(summary = "Download staff import template", description = "Returns the Excel template for staff-account imports.")
    public ResponseEntity<byte[]> staffTemplate() throws IOException {
        return xlsx("staff-import-template.xlsx", excelService.staffTemplate());
    }

    @PostMapping("/imports/rooms")
    @Operation(summary = "Import rooms", description = "Validates and applies a room import workbook.")
    public ApiResponse<?> importRooms(@RequestParam MultipartFile file) throws IOException {
        storageService.store(file);
        return ApiResponse.ok(excelService.importRooms(file));
    }

    @PostMapping("/imports/staff")
    @Operation(summary = "Import staff accounts", description = "Validates and applies a staff-account import workbook.")
    public ApiResponse<?> importStaff(@RequestParam MultipartFile file) throws IOException {
        storageService.store(file);
        return ApiResponse.ok(excelService.importStaff(file));
    }

    @GetMapping("/exports/rooms")
    @Operation(summary = "Export rooms", description = "Exports rooms visible to the caller for one floor.")
    public ResponseEntity<byte[]> exportRooms(@RequestParam Long floorId) throws IOException {
        return xlsx("rooms.xlsx", excelService.exportRooms(floorId));
    }

    @GetMapping("/exports/staff")
    @Operation(summary = "Export staff accounts", description = "Exports staff accounts visible to the caller.")
    public ResponseEntity<byte[]> exportStaff() throws IOException {
        return xlsx("staff.xlsx", excelService.exportStaff());
    }

    @GetMapping("/exports/check-ins")
    @Operation(summary = "Export check-ins", description = "Exports check-in records visible to the caller for one floor.")
    public ResponseEntity<byte[]> exportCheckIns(@RequestParam Long floorId) throws IOException {
        return xlsx("check-ins.xlsx", excelService.exportCheckIns(floorId));
    }

    @GetMapping("/exports/operation-logs")
    @Operation(summary = "Export room operation logs", description = "Exports room-operation logs visible to the caller for one floor.")
    public ResponseEntity<byte[]> exportOperationLogs(@RequestParam Long floorId) throws IOException {
        return xlsx("operation-logs.xlsx", excelService.exportOperationLogs(floorId));
    }

    @GetMapping("/jobs")
    @Operation(summary = "List import and export jobs", description = "Returns persisted import/export job history.")
    public ApiResponse<?> jobs() {
        return ApiResponse.ok(jobs.findAll());
    }

    private ResponseEntity<byte[]> xlsx(String fileName, byte[] body) {
        return ResponseEntity.ok()
                .contentType(XLSX)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(fileName).build().toString())
                .body(body);
    }
}

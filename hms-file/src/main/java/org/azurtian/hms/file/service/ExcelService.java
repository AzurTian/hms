package org.azurtian.hms.file.service;

import org.azurtian.hms.common.enums.ImportJobStatus;
import org.azurtian.hms.common.enums.RoomStatus;
import org.azurtian.hms.common.exception.BizException;
import org.azurtian.hms.framework.security.CurrentUserContext;
import org.azurtian.hms.framework.security.PermissionGuard;
import org.azurtian.hms.file.domain.ImportExportJob;
import org.azurtian.hms.file.repo.ImportExportJobRepository;
import org.azurtian.hms.hotel.domain.CheckInRecord;
import org.azurtian.hms.hotel.domain.Room;
import org.azurtian.hms.hotel.domain.RoomOperationLog;
import org.azurtian.hms.hotel.repo.CheckInRecordRepository;
import org.azurtian.hms.hotel.repo.FloorRepository;
import org.azurtian.hms.hotel.repo.RoomOperationLogRepository;
import org.azurtian.hms.hotel.repo.RoomRepository;
import org.azurtian.hms.hotel.service.HotelScopeService;
import org.azurtian.hms.system.domain.SysUser;
import org.azurtian.hms.system.repo.SysRoleRepository;
import org.azurtian.hms.system.repo.SysUserRepository;
import org.azurtian.hms.system.service.SystemAdminService;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Service
public class ExcelService {
    private final PermissionGuard permissionGuard;
    private final ImportExportJobRepository jobs;
    private final RoomRepository rooms;
    private final CheckInRecordRepository checkIns;
    private final RoomOperationLogRepository operationLogs;
    private final FloorRepository floors;
    private final HotelScopeService scopeService;
    private final SysUserRepository users;
    private final SysRoleRepository roles;
    private final SystemAdminService systemAdminService;
    private final PasswordEncoder passwordEncoder;

    public ExcelService(PermissionGuard permissionGuard, ImportExportJobRepository jobs, RoomRepository rooms,
                        CheckInRecordRepository checkIns, RoomOperationLogRepository operationLogs,
                        FloorRepository floors, HotelScopeService scopeService, SysUserRepository users,
                        SysRoleRepository roles, SystemAdminService systemAdminService, PasswordEncoder passwordEncoder) {
        this.permissionGuard = permissionGuard;
        this.jobs = jobs;
        this.rooms = rooms;
        this.checkIns = checkIns;
        this.operationLogs = operationLogs;
        this.floors = floors;
        this.scopeService = scopeService;
        this.users = users;
        this.roles = roles;
        this.systemAdminService = systemAdminService;
        this.passwordEncoder = passwordEncoder;
    }

    public byte[] roomTemplate() throws IOException {
        return workbook("rooms", List.of("hotelId", "buildingId", "floorId", "roomTypeId", "roomNo", "status", "remark"),
                "status values: " + String.join(",", java.util.Arrays.stream(RoomStatus.values()).map(Enum::name).toList()));
    }

    public byte[] staffTemplate() throws IOException {
        return workbook("staff", List.of("username", "displayName", "phone", "password", "roleCode", "enabled"), "enabled: true/false");
    }

    public ImportExportJob importRooms(MultipartFile file) throws IOException {
        permissionGuard.require("hotel:room:import");
        ImportExportJob job = newJob("ROOM_IMPORT", file.getOriginalFilename());
        List<String> errors = new ArrayList<>();
        int success = 0;
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                try {
                    Room room = new Room();
                    room.setHotelId((long) row.getCell(0).getNumericCellValue());
                    room.setBuildingId((long) row.getCell(1).getNumericCellValue());
                    room.setFloorId((long) row.getCell(2).getNumericCellValue());
                    room.setRoomTypeId((long) row.getCell(3).getNumericCellValue());
                    room.setRoomNo(row.getCell(4).getStringCellValue());
                    room.setStatus(RoomStatus.valueOf(row.getCell(5).getStringCellValue()));
                    room.setRemark(row.getCell(6) == null ? null : row.getCell(6).getStringCellValue());
                    floors.findById(room.getFloorId()).orElseThrow(() -> new BizException("Floor does not exist"));
                    if (rooms.existsByFloorIdAndRoomNo(room.getFloorId(), room.getRoomNo())) {
                        throw new BizException("Duplicate room number");
                    }
                    if (!CurrentUserContext.required().canAccess(room.getHotelId(), room.getBuildingId(), room.getFloorId())) {
                        throw new BizException("Outside data scope");
                    }
                    rooms.save(room);
                    success++;
                } catch (RuntimeException ex) {
                    errors.add("row " + (i + 1) + ": " + ex.getMessage());
                }
            }
        }
        finish(job, success, errors);
        return job;
    }

    public ImportExportJob importStaff(MultipartFile file) throws IOException {
        permissionGuard.require("system:user:import");
        ImportExportJob job = newJob("STAFF_IMPORT", file.getOriginalFilename());
        List<String> errors = new ArrayList<>();
        int success = 0;
        try (Workbook workbook = new XSSFWorkbook(file.getInputStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                try {
                    String username = row.getCell(0).getStringCellValue();
                    String roleCode = row.getCell(4).getStringCellValue();
                    Long roleId = roles.findByCode(roleCode).orElseThrow(() -> new BizException("Role not found: " + roleCode)).getId();
                    if (users.existsByUsername(username)) {
                        throw new BizException("Username already exists");
                    }
                    SysUser user = new SysUser();
                    user.setUsername(username);
                    user.setDisplayName(row.getCell(1).getStringCellValue());
                    user.setPhone(row.getCell(2).getStringCellValue());
                    user.setPassword(passwordEncoder.encode(row.getCell(3).getStringCellValue()));
                    user.setEnabled(row.getCell(5).getBooleanCellValue());
                    SysUser saved = users.save(user);
                    systemAdminService.assignRoles(saved.getId(), List.of(roleId));
                    success++;
                } catch (RuntimeException ex) {
                    errors.add("row " + (i + 1) + ": " + ex.getMessage());
                }
            }
        }
        finish(job, success, errors);
        return job;
    }

    public byte[] exportRooms(Long floorId) throws IOException {
        permissionGuard.require("hotel:room:export");
        List<Room> scoped = scopeService.filterRooms(rooms.findByFloorId(floorId));
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("rooms");
            writeHeader(sheet, List.of("roomId", "floorId", "roomNo", "status", "remark"));
            int rowIndex = 1;
            for (Room room : scoped) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(room.getId());
                row.createCell(1).setCellValue(room.getFloorId());
                row.createCell(2).setCellValue(room.getRoomNo());
                row.createCell(3).setCellValue(room.getStatus().name());
                row.createCell(4).setCellValue(room.getRemark());
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportStaff() throws IOException {
        permissionGuard.require("system:user:export");
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("staff");
            writeHeader(sheet, List.of("userId", "username", "displayName", "phone", "enabled"));
            int rowIndex = 1;
            for (SysUser user : users.findAll()) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(user.getId());
                row.createCell(1).setCellValue(user.getUsername());
                row.createCell(2).setCellValue(user.getDisplayName());
                row.createCell(3).setCellValue(user.getPhone());
                row.createCell(4).setCellValue(user.isEnabled());
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportCheckIns(Long floorId) throws IOException {
        permissionGuard.require("hotel:checkin:list");
        List<CheckInRecord> scoped = checkIns.findByFloorId(floorId).stream()
                .filter(record -> CurrentUserContext.required().canAccess(record.getHotelId(), record.getBuildingId(), record.getFloorId()))
                .toList();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("check-ins");
            writeHeader(sheet, List.of("id", "roomId", "guestName", "phone", "status", "checkInTime", "actualCheckoutTime"));
            int rowIndex = 1;
            for (CheckInRecord record : scoped) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(record.getId());
                row.createCell(1).setCellValue(record.getRoomId());
                row.createCell(2).setCellValue(record.getGuestName());
                row.createCell(3).setCellValue(record.getPhone());
                row.createCell(4).setCellValue(record.getStatus().name());
                row.createCell(5).setCellValue(String.valueOf(record.getCheckInTime()));
                row.createCell(6).setCellValue(String.valueOf(record.getActualCheckoutTime()));
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }

    public byte[] exportOperationLogs(Long floorId) throws IOException {
        permissionGuard.require("hotel:operation:list");
        List<RoomOperationLog> scoped = operationLogs.findByFloorId(floorId).stream()
                .filter(record -> CurrentUserContext.required().canAccess(record.getHotelId(), record.getBuildingId(), record.getFloorId()))
                .toList();
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("operation-logs");
            writeHeader(sheet, List.of("id", "roomId", "type", "oldStatus", "newStatus", "actor", "source"));
            int rowIndex = 1;
            for (RoomOperationLog record : scoped) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(record.getId());
                row.createCell(1).setCellValue(record.getRoomId());
                row.createCell(2).setCellValue(record.getOperationType().name());
                row.createCell(3).setCellValue(record.getOldStatus() == null ? "" : record.getOldStatus().name());
                row.createCell(4).setCellValue(record.getNewStatus() == null ? "" : record.getNewStatus().name());
                row.createCell(5).setCellValue(record.getActorUsername());
                row.createCell(6).setCellValue(record.getSourceClient());
            }
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private ImportExportJob newJob(String type, String fileName) {
        ImportExportJob job = new ImportExportJob();
        job.setJobType(type);
        job.setFileName(fileName);
        job.setActorId(CurrentUserContext.requiredUserId());
        job.setStatus(ImportJobStatus.PROCESSING);
        return jobs.save(job);
    }

    private void finish(ImportExportJob job, int success, List<String> errors) {
        job.setSuccessCount(success);
        job.setFailureCount(errors.size());
        job.setErrorDetails(String.join("\n", errors));
        job.setStatus(errors.isEmpty() ? ImportJobStatus.SUCCESS : success > 0 ? ImportJobStatus.PARTIAL_FAILED : ImportJobStatus.FAILED);
        jobs.save(job);
    }

    private byte[] workbook(String sheetName, List<String> headers, String guidance) throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet(sheetName);
            writeHeader(sheet, headers);
            sheet.createRow(1).createCell(0).setCellValue(guidance);
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private void writeHeader(Sheet sheet, List<String> headers) {
        Row header = sheet.createRow(0);
        for (int i = 0; i < headers.size(); i++) {
            header.createCell(i).setCellValue(headers.get(i));
        }
    }
}

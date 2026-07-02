package org.azurtian.hms.file.service;

import org.azurtian.hms.framework.security.CurrentUserContext;
import org.azurtian.hms.file.domain.FileRecord;
import org.azurtian.hms.file.repo.FileRecordRepository;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

@Service
@EnableConfigurationProperties(FileStorageProperties.class)
public class LocalFileStorageService {
    private final FileStorageProperties properties;
    private final FileRecordRepository files;

    public LocalFileStorageService(FileStorageProperties properties, FileRecordRepository files) {
        this.properties = properties;
        this.files = files;
    }

    public FileRecord store(MultipartFile upload) throws IOException {
        Path root = Files.createDirectories(Path.of(properties.getStoragePath()));
        Path target = root.resolve(UUID.randomUUID() + "-" + upload.getOriginalFilename());
        upload.transferTo(target);
        FileRecord record = new FileRecord();
        record.setOriginalName(upload.getOriginalFilename());
        record.setStoragePath(target.toString());
        record.setContentType(upload.getContentType());
        record.setSizeBytes(upload.getSize());
        record.setActorId(CurrentUserContext.requiredUserId());
        return files.save(record);
    }
}

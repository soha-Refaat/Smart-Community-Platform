package com.smartcommunity.platform.serviceimpl;

import com.smartcommunity.platform.exception.FileStorageException;
import com.smartcommunity.platform.service.FileStorageService;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import java.util.UUID;

@Service
@Log4j2
public class FileStorageServiceImpl implements FileStorageService {
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg", "image/png", "image/webp", "image/gif"
    );

    @Value("${app.upload.base-dir}")
    private String baseDir;

    @Value("${app.upload.max-size-mb}")
    private long maxSizeMb;

    @Value("${app.upload.public-path:/uploads}")
    private String publicPath;


    @Override
    public String store(MultipartFile file, String subDirectory) {
        if(file == null || file.isEmpty()){
            throw new FileStorageException("The file is empty or does not exist.");
        }
        if(file.getSize() > maxSizeMb * 1024 * 1024){
            throw new FileStorageException("File size exceeds the maximum allowed limit (" + maxSizeMb + " MB).");
        }

        String contentType = file.getContentType();
        if(contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())){
            throw new FileStorageException("File type is not allowed. Only JPEG, PNG, WEBP, and GIF files are permitted.");
        }

        try{
            Path targetDir = Paths.get(baseDir, subDirectory).normalize().toAbsolutePath();
            Files.createDirectories(targetDir);

            String originalName = StringUtils.cleanPath(
                    file.getOriginalFilename() != null ? file.getOriginalFilename() : "file");

            String extension = "";
            int dot = originalName.lastIndexOf('.');
            if(dot>=0){
                extension = originalName.substring(dot);
            }
            String storedName = UUID.randomUUID() + extension;
            Path targetFile = targetDir.resolve(storedName);

            try (var in = file.getInputStream()) {
                Files.copy(in, targetFile, StandardCopyOption.REPLACE_EXISTING);
            }

            String url = publicPath + "/" + subDirectory + "/" + storedName;
            log.info("File stored: {} ({} bytes) -> {}", originalName, file.getSize(), url);
            return url;

        }catch (Exception ex){
            throw new FileStorageException("Failed to save the file. Please try again.", ex);
        }

    }
}

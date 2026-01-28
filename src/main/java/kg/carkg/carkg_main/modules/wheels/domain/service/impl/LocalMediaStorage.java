package kg.carkg.carkg_main.modules.wheels.domain.service.impl;

import kg.carkg.carkg_main.shared.common.BadRequestException;
import kg.carkg.carkg_main.modules.wheels.domain.service.MediaStorage;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.nio.file.*;
import java.util.Set;
import java.util.UUID;

@Service
public class LocalMediaStorage implements MediaStorage {

    private final Path root = Paths.get("uploads");


    @Override
    public String save(MultipartFile file) {
        try {
            Files.createDirectories(root);

            String original = file.getOriginalFilename();
            String ext = "";
            if (StringUtils.hasText(original) && original.contains(".")) {
                ext = original.substring(original.lastIndexOf('.'));
            }

            String filename = UUID.randomUUID() + ext;
            Path target = root.resolve(filename);

            try (InputStream in = file.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/media/" + filename;
        } catch (Exception e) {
            throw new BadRequestException("Failed to save media");
        }
    }
}

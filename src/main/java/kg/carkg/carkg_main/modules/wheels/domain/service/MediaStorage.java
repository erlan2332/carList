package kg.carkg.carkg_main.modules.wheels.domain.service;

import org.springframework.web.multipart.MultipartFile;

public interface MediaStorage {
    String save(MultipartFile file);
}

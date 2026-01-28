package kg.carkg.carkg_main.modules.wheels.controller.publicapi;

import kg.carkg.carkg_main.shared.common.NotFoundException;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/media")
public class MediaController {

    private final Path root = Paths.get("uploads");

    @GetMapping("/{filename}")
    public ResponseEntity<Resource> get(@PathVariable String filename) {
        try {
            Path file = root.resolve(filename).normalize();
            if (!file.startsWith(root)) throw new NotFoundException("Not found");

            Resource resource = new FileSystemResource(file);
            if (!resource.exists()) throw new NotFoundException("Not found");

            MediaType contentType = MediaTypeFactory
                    .getMediaType(resource)
                    .orElse(MediaType.APPLICATION_OCTET_STREAM);

            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(resource);

        } catch (Exception e) {
            throw new NotFoundException("Not found");
        }
    }
}

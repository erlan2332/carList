package kg.carkg.carkg_main.modules.wheels.domain.service.impl;

import kg.carkg.carkg_main.modules.wheels.domain.service.CodeGenerator;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;

@Service
public class SixDigitCodeGenerator implements CodeGenerator {

    private final SecureRandom random = new SecureRandom();

    @Override
    public String nextCode() {
        return String.format("%06d", random.nextInt(1_000_000));
    }
}

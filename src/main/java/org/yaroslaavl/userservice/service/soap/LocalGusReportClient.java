package org.yaroslaavl.userservice.service.soap;

import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Component
@Profile("local")
public class LocalGusReportClient implements GusReportClient {

    private static final String REPORT_PATH = "mock/company-data.xml";

    @Override
    public String findByNip(String nip) {
        if (nip == null || !nip.matches("\\d{10}")) {
            throw new IllegalArgumentException("NIP must contain exactly 10 digits");
        }

        try (InputStream input = new ClassPathResource(REPORT_PATH).getInputStream()) {
            String report = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            return report.replace("{{nip}}", nip);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read local GUS report", e);
        }
    }
}

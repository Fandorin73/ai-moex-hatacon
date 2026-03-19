package com.polymarket.analyst.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;

@Slf4j
@Service
public class ReportExportService {

    private final ObjectMapper objectMapper;
    private final String outputDir;

    public ReportExportService(ObjectMapper objectMapper,
                                @Value("${app.output-dir:./output}") String outputDir) {
        this.objectMapper = objectMapper.copy()
                .enable(SerializationFeature.INDENT_OUTPUT);
        this.outputDir = outputDir;
    }

    @PostConstruct
    public void init() {
        File dir = new File(outputDir);
        if (!dir.exists() && dir.mkdirs()) {
            log.info("Created output directory: {}", dir.getAbsolutePath());
        }
    }

    public void save(String filename, Object data) {
        File file = new File(outputDir, filename);
        try {
            objectMapper.writeValue(file, data);
            log.info("Saved report: {}", file.getAbsolutePath());
        } catch (IOException e) {
            log.error("Failed to save {}: {}", filename, e.getMessage());
        }
    }
}

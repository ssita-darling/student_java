package edu.course.lab05;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Загружает UTF-8-файл наблюдений с разделителем ';'. */
public final class SampleFileLoader {
    private static final String HEADER = "id;label;source;featureCount;status";

    public LoadResult load(Path path) {
        if (path == null) throw new IllegalArgumentException("path must not be null");
        final List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new DataLoadingException("Cannot read data file: " + path, exception);
        }
        if (lines.isEmpty()) {
            throw new DataLoadingException("Data file is empty: " + path,
                    new IllegalArgumentException("Missing header"));
        }
        if (!HEADER.equals(lines.get(0))) {
            throw new DataLoadingException("Invalid header in data file: " + path,
                    new IllegalArgumentException("Expected header: " + HEADER));
        }

        List<DataSample> samples = new ArrayList<>();
        List<ValidationError> errors = new ArrayList<>();
        for (int index = 1; index < lines.size(); index++) {
            String line = lines.get(index);
            int lineNumber = index + 1;
            if (line.isBlank()) continue;
            String[] fields = line.split(";", -1);
            if (fields.length != 5) {
                errors.add(new ValidationError(lineNumber, "row", "Expected 5 fields"));
                continue;
            }

            String id = fields[0].trim();
            String label = fields[1].trim();
            String source = fields[2].trim();
            int featureCount = 0;
            SampleStatus status = null;
            boolean valid = true;

            if (id.isEmpty()) { errors.add(new ValidationError(lineNumber, "id", "Must not be empty")); valid = false; }
            if (label.isEmpty()) { errors.add(new ValidationError(lineNumber, "label", "Must not be empty")); valid = false; }
            if (source.isEmpty()) { errors.add(new ValidationError(lineNumber, "source", "Must not be empty")); valid = false; }
            try {
                featureCount = Integer.parseInt(fields[3].trim());
                if (featureCount <= 0) {
                    errors.add(new ValidationError(lineNumber, "featureCount", "Must be positive"));
                    valid = false;
                }
            } catch (NumberFormatException exception) {
                errors.add(new ValidationError(lineNumber, "featureCount", "Must be an integer"));
                valid = false;
            }
            try {
                status = SampleStatus.valueOf(fields[4].trim());
            } catch (IllegalArgumentException exception) {
                errors.add(new ValidationError(lineNumber, "status", "Unknown status"));
                valid = false;
            }
            if (valid) samples.add(new DataSample(id, label, source, featureCount, status));
        }
        return new LoadResult(samples, errors);
    }
}
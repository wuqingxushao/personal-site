package com.personalsite.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Configuration
public class UploadStorageConfig {

    private static final Logger log = LoggerFactory.getLogger(UploadStorageConfig.class);

    @Bean
    public Path uploadRootPath(AppProperties appProperties) {
        String configured = appProperties.getUpload().getDir();
        String dirName = (configured == null || configured.isBlank()) ? "uploads" : configured.trim();
        Path configuredPath = Paths.get(dirName);

        Set<Path> candidates = new LinkedHashSet<>();
        if (configuredPath.isAbsolute()) {
            candidates.add(configuredPath.normalize());
        } else {
            Path cwd = Path.of(System.getProperty("user.dir")).toAbsolutePath().normalize();
            candidates.add(cwd.resolve(configuredPath).normalize());
            candidates.add(cwd.resolve("backend").resolve(configuredPath).normalize());
            if (cwd.getParent() != null) {
                candidates.add(cwd.getParent().resolve(configuredPath).normalize());
            }
        }

        Path chosen = pickExistingUploadRoot(candidates);
        try {
            Files.createDirectories(chosen);
        } catch (IOException ex) {
            throw new IllegalStateException("无法创建上传目录: " + chosen, ex);
        }
        log.info("媒体文件目录: {}", chosen);
        return chosen;
    }

    private static Path pickExistingUploadRoot(Set<Path> candidates) {
        List<Path> withFiles = new ArrayList<>();
        List<Path> emptyDirs = new ArrayList<>();
        for (Path candidate : candidates) {
            if (!Files.isDirectory(candidate)) {
                continue;
            }
            if (directoryHasFiles(candidate)) {
                withFiles.add(candidate);
            } else {
                emptyDirs.add(candidate);
            }
        }
        if (!withFiles.isEmpty()) {
            return withFiles.get(0);
        }
        if (!emptyDirs.isEmpty()) {
            return emptyDirs.get(0);
        }
        if (candidates.isEmpty()) {
            return Path.of(System.getProperty("user.dir")).resolve("uploads").toAbsolutePath().normalize();
        }
        return candidates.iterator().next();
    }

    private static boolean directoryHasFiles(Path dir) {
        try (var stream = Files.list(dir)) {
            return stream.anyMatch(Files::isRegularFile);
        } catch (IOException ex) {
            return false;
        }
    }
}

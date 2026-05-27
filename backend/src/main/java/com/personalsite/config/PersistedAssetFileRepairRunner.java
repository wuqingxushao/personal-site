package com.personalsite.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * V8 迁移删除的历史天气替换图，对应磁盘文件在此清理（幂等）。
 */
@Component
public class PersistedAssetFileRepairRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PersistedAssetFileRepairRunner.class);

    private static final List<String> REMOVED_UPLOAD_NAMES = List.of(
            "weather-rain-clean-85e38d5d.png",
            "weather-rain-clean-e842ddf4.png",
            "weather-rain-clean-99e29bf5.png"
    );

    private final Path uploadRoot;

    public PersistedAssetFileRepairRunner(Path uploadRootPath) {
        this.uploadRoot = uploadRootPath;
    }

    @Override
    public void run(ApplicationArguments args) {
        for (String name : REMOVED_UPLOAD_NAMES) {
            Path target = uploadRoot.resolve(name).normalize();
            if (!target.startsWith(uploadRoot)) {
                continue;
            }
            try {
                if (Files.deleteIfExists(target)) {
                    log.info("Removed obsolete upload file: {}", name);
                }
            } catch (Exception ex) {
                log.warn("Could not remove obsolete upload {}: {}", name, ex.toString());
            }
        }
    }
}

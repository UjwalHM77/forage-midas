package com.jpmc.midascore;

import org.springframework.stereotype.Component;
import org.testcontainers.shaded.org.apache.commons.io.IOUtils;

import java.io.InputStream;

@Component
public class FileLoader {
    public String[] loadStrings(String path) {
        try {
            InputStream inputStream = this.getClass().getResourceAsStream(path);
            String fileText = IOUtils.toString(inputStream, "UTF-8");
            String[] lines = fileText.split("\n");
            for (int i = 0; i < lines.length; i++) {
                lines[i] = lines[i].replace("\r", "").trim();
            }
            return lines;
        } catch (Exception e) {
            return null;
        }
    }
}

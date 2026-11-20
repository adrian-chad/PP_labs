package org.busfactory;

import java.io.*;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class ArchiveHandler {

    // Упаковка списка файлов в ZIP-архив
    public static void packToZip(List<String> filePaths, String zipFilePath) {
        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(zipFilePath))) {
            for (String filePath : filePaths) {
                File file = new File(filePath);
                if (!file.exists()) continue;

                try (FileInputStream fis = new FileInputStream(file)) {
                    ZipEntry zipEntry = new ZipEntry(file.getName());
                    zos.putNextEntry(zipEntry);
                    fis.transferTo(zos);
                    zos.closeEntry();
                }
            }
            System.out.println("Файлы успешно упакованы в ZIP: " + zipFilePath);
        } catch (IOException e) {
            System.err.println("Ошибка создания ZIP-архива: " + e.getMessage());
        }
    }

    // Упаковка списка файлов в JAR-архив
    public static void packToJar(List<String> filePaths, String jarFilePath) {
        try (JarOutputStream jos = new JarOutputStream(new FileOutputStream(jarFilePath))) {
            for (String filePath : filePaths) {
                File file = new File(filePath);
                if (!file.exists()) continue;

                try (FileInputStream fis = new FileInputStream(file)) {
                    JarEntry jarEntry = new JarEntry(file.getName());
                    jos.putNextEntry(jarEntry);
                    fis.transferTo(jos);
                    jos.closeEntry();
                }
            }
            System.out.println("Файлы успешно упакованы в JAR: " + jarFilePath);
        } catch (IOException e) {
            System.err.println("Ошибка создания JAR-архива: " + e.getMessage());
        }
    }

    // Распаковка ZIP-архива в указанную папку
    public static void extractZip(String zipFilePath, String destDir) {
        File dir = new File(destDir);
        if (!dir.exists()) dir.mkdirs();

        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                File outFile = new File(dir, entry.getName());
                try (FileOutputStream fos = new FileOutputStream(outFile)) {
                    zis.transferTo(fos);
                }
                zis.closeEntry();
            }
            System.out.println("Архив распакован в папку: " + destDir);
        } catch (IOException e) {
            System.err.println("Ошибка распаковки ZIP: " + e.getMessage());
        }
    }
}

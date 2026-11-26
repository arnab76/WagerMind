package com.wagermind.util;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

public final class FileUtil {

    private static final String UPLOAD_DIRECTORY_PROPERTY =
            "wagermind.upload.dir";

    private FileUtil() {
        // Prevent object creation.
    }

    /**
     * Returns the configured upload directory.
     *
     * The default directory is:
     * user.home/wagermind/uploads
     */
    public static Path getUploadDirectory() {

        String configuredDirectory =
                System.getProperty(UPLOAD_DIRECTORY_PROPERTY);

        if (configuredDirectory != null
                && !configuredDirectory.trim().isEmpty()) {

            return Paths.get(configuredDirectory)
                    .toAbsolutePath()
                    .normalize();
        }

        return Paths.get(
                System.getProperty("user.home"),
                "wagermind",
                "uploads"
        ).toAbsolutePath().normalize();
    }

    /**
     * Creates the upload directory if it does not exist.
     */
    public static Path createUploadDirectory() throws IOException {

        Path directory = getUploadDirectory();

        Files.createDirectories(directory);

        return directory;
    }

    /**
     * Removes unsafe characters and path information
     * from an uploaded filename.
     */
    public static String sanitizeFileName(String originalFileName) {

        if (originalFileName == null
                || originalFileName.trim().isEmpty()) {

            return "uploaded_file";
        }

        // Remove any directory information.
        String fileName = originalFileName.replace('\\', '/');

        int lastSlash = fileName.lastIndexOf('/');

        if (lastSlash >= 0) {
            fileName = fileName.substring(lastSlash + 1);
        }

        // Remove control characters.
        fileName = fileName.replaceAll("[\\p{Cntrl}]", "");

        // Keep only safe filename characters.
        fileName = fileName.replaceAll("[^a-zA-Z0-9.-]", "");

        // Avoid filenames consisting only of dots.
        if (fileName.isEmpty()
                || fileName.matches("\\.+")) {

            return "uploaded_file";
        }

        return fileName;
    }

    /**
     * Extracts the extension from a filename.
     *
     * Example:
     * document.pdf -> pdf
     */
    public static String getFileExtension(String fileName) {

        if (fileName == null || fileName.trim().isEmpty()) {
            return "";
        }

        String safeName = sanitizeFileName(fileName);

        int dotIndex = safeName.lastIndexOf('.');

        if (dotIndex <= 0 || dotIndex == safeName.length() - 1) {
            return "";
        }

        return safeName.substring(dotIndex + 1)
                .toLowerCase();
    }

    /**
     * Checks whether the uploaded file is within the
     * maximum permitted size.
     *
     * @param fileSize uploaded file size in bytes
     * @param maxSize maximum permitted size in bytes
     */
    public static boolean isFileSizeValid(
            long fileSize,
            long maxSize) {

        return fileSize > 0 && fileSize <= maxSize;
    }

    /**
     * Saves an uploaded file using a unique filename.
     *
     * The original filename is not used as the physical
     * storage filename.
     *
     * @param inputStream uploaded file input stream
     * @param originalFileName original uploaded filename
     * @param maxSize maximum permitted size in bytes
     * @return absolute path of the saved file
     */
    public static Path saveUploadedFile(
            InputStream inputStream,
            String originalFileName,
            long maxSize) throws IOException {

        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "Uploaded file stream cannot be null."
            );
        }

        if (maxSize <= 0) {
            throw new IllegalArgumentException(
                    "Maximum file size must be greater than zero."
            );
        }

        String safeFileName = sanitizeFileName(originalFileName);

        String extension = getFileExtension(safeFileName);

        String storedFileName = UUID.randomUUID().toString();

        if (!extension.isEmpty()) {
            storedFileName += "." + extension;
        }

        Path uploadDirectory = createUploadDirectory();

        Path destination = uploadDirectory
                .resolve(storedFileName)
                .normalize();

        // Ensure the destination remains inside the upload directory.
        if (!destination.startsWith(uploadDirectory)) {
            throw new SecurityException(
                    "Invalid upload destination."
            );
        }

        long copiedBytes;

        try (InputStream stream = inputStream) {

            copiedBytes = Files.copy(
                    stream,
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );
        }

        // Remove the file if it exceeds the configured limit.
        if (!isFileSizeValid(copiedBytes, maxSize)) {

            Files.deleteIfExists(destination);

            throw new IOException(
                    "Uploaded file is empty or exceeds the maximum size."
            );
        }

        return destination;
    }

    /**
     * Deletes a stored uploaded file.
     */
    public static boolean deleteFile(String storedPath)
            throws IOException {

        if (storedPath == null || storedPath.trim().isEmpty()) {
            return false;
        }

        Path uploadDirectory = getUploadDirectory();

        Path filePath = Paths.get(storedPath)
                .toAbsolutePath()
                .normalize();

        // Only allow deletion of files inside the upload directory.
        if (!filePath.startsWith(uploadDirectory)) {
            throw new SecurityException(
                    "Cannot delete files outside the upload directory."
            );
        }

        return Files.deleteIfExists(filePath);
    }
}
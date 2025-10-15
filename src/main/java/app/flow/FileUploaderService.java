package app.flow;

import org.apache.commons.net.ftp.FTP;
import org.apache.commons.net.ftp.FTPClient;
import org.apache.commons.net.ftp.FTPReply;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// NOTE: This class uses Apache Commons Net FTPClient.

public class FileUploaderService {

    private final String ftpHost;
    private final String ftpUser;
    private final String ftpPass;
    private final int ftpPort;
    private final String wpRootPath;
    private final String siteBaseUrl;

    public FileUploaderService(String ftpHost, String ftpUser, String ftpPass, int ftpPort, String wpRootPath, String siteBaseUrl) {
        this.ftpHost = ftpHost;
        this.ftpUser = ftpUser;
        this.ftpPass = ftpPass;
        this.ftpPort = ftpPort;
        this.wpRootPath = wpRootPath;
        this.siteBaseUrl = siteBaseUrl;
    }

    /**
     * Uploads a local file to the WordPress uploads directory via standard FTP.
     * @param localFile The locally generated JPG file.
     * @return The public URL of the uploaded file.
     */
    public String uploadFileAndGetUrl(File localFile) throws Exception {
        if (ftpUser == null || ftpPass == null) {
            throw new IllegalStateException("FTP credentials are not provided.");
        }

        FTPClient ftpClient = new FTPClient();

        // 1. Determine the remote directory path
        LocalDateTime now = LocalDateTime.now();
        String year = now.format(DateTimeFormatter.ofPattern("yyyy"));
        String month = now.format(DateTimeFormatter.ofPattern("MM"));

        // Path of the directory the file will go into (absolute path)
        String remoteYearMonthDir = "wp-content/uploads";
        String fullRemoteDirPath = wpRootPath + remoteYearMonthDir;
        String remoteFilePath = fullRemoteDirPath + "/" + localFile.getName();

        try {
            // 2. Connect and Log in (Port 21)
            ftpClient.connect(ftpHost, ftpPort);
            if (!FTPReply.isPositiveCompletion(ftpClient.getReplyCode())) {
                throw new IOException("FTP connection failed: " + ftpClient.getReplyString());
            }
            if (!ftpClient.login(ftpUser, ftpPass)) {
                throw new IOException("FTP login failed.");
            }

            // 3. Set required transfer parameters
            ftpClient.enterLocalPassiveMode();
            ftpClient.setFileType(FTP.BINARY_FILE_TYPE);

            // 4. Ensure the necessary directory structure exists (NEW/IMPROVED LOGIC)
            makeRemoteDirectories(ftpClient, fullRemoteDirPath);

            // 5. Upload the file
            try (InputStream inputStream = new FileInputStream(localFile)) {
                System.out.println("-> Uploading file to: " + remoteFilePath);
                boolean success = ftpClient.storeFile(remoteFilePath, inputStream);

                if (!success) {
                    throw new IOException("Failed to upload file. Server reply: " + ftpClient.getReplyString());
                }
            }

            // 6. Return the public URL
            return siteBaseUrl + "/wp-content/uploads/" + localFile.getName();

        } finally {
            try {
                if (ftpClient.isConnected()) {
                    ftpClient.logout();
                    ftpClient.disconnect();
                }
            } catch (IOException e) {
                System.err.println("Error closing FTP connection: " + e.getMessage());
            }
        }
    }

    /**
     * Creates nested directories on the FTP server if they don't exist,
     * starting from the absolute root and navigating to the web-accessible path.
     * * @param ftpClient The active FTP client.
     * @param remoteDir The full absolute path to the directory that must exist
     * (e.g., /public_html/wp-content/uploads/2025/10).
     * @return True if the path exists/was successfully created, false otherwise.
     */
    private boolean makeRemoteDirectories(FTPClient ftpClient, String remoteDir) throws IOException {

        // We expect the path to be like: /home/ecostar2/public_html/wp-content/uploads/2025/10

        // 1. Try to navigate to the target directory directly (if it already exists)
        if (ftpClient.changeWorkingDirectory(remoteDir)) {
            return true;
        }

        // 2. The path doesn't exist. Now we need to create it recursively.

        // Attempt to change to the WordPress root path first to stabilize the starting point
        if (!ftpClient.changeWorkingDirectory(wpRootPath)) {
            System.err.println("Error: Cannot change working directory to root path: " + wpRootPath);
            return false;
        }

        // The relative path we need to create is from 'wp-content/...' onwards
        String relativePathToCreate = remoteDir.substring(wpRootPath.length());
        String[] pathParts = relativePathToCreate.split("/");

        // Iterate through the parts and create/navigate sequentially
        for (String dirPart : pathParts) {
            if (dirPart.isEmpty()) continue;

            // If changing directory fails, it means the folder doesn't exist
            if (!ftpClient.changeWorkingDirectory(dirPart)) {
                // Create the directory
                if (!ftpClient.makeDirectory(dirPart)) {
                    System.err.println("Error: Failed to create directory '" + dirPart + "'. Reply: " + ftpClient.getReplyString());
                    return false;
                }
                // Navigate into the newly created directory
                if (!ftpClient.changeWorkingDirectory(dirPart)) {
                    System.err.println("Error: Failed to navigate into newly created directory '" + dirPart + "'.");
                    return false;
                }
            }
        }
        // Final check: Did we land in the correct directory?
        return ftpClient.printWorkingDirectory().endsWith(remoteDir);
    }
}
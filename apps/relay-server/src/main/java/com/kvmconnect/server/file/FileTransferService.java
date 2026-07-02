package com.kvmconnect.server.file;

import com.kvmconnect.common.dto.FileTransferRequest;
import com.kvmconnect.common.util.Checksums;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class FileTransferService {
    private final Path downloadFolder;

    public FileTransferService(@Value("${kvm.download-folder:downloads}") Path downloadFolder) {
        this.downloadFolder = downloadFolder;
    }

    public Path store(FileTransferRequest request, byte[] data) throws IOException {
        if (request.size() != data.length) {
            throw new IllegalArgumentException("File size does not match metadata");
        }
        if (!request.checksumSha256().equalsIgnoreCase(Checksums.sha256(data))) {
            throw new IllegalArgumentException("File checksum does not match metadata");
        }
        Files.createDirectories(downloadFolder);
        Path destination = downloadFolder.resolve(Path.of(request.fileName()).getFileName()).normalize();
        Files.write(destination, data);
        return destination;
    }
}

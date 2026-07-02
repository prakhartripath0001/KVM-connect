package com.kvmconnect.server.web;

import com.kvmconnect.common.dto.FileTransferRequest;
import com.kvmconnect.common.dto.PairingRequest;
import com.kvmconnect.common.dto.PairingResponse;
import com.kvmconnect.server.auth.PairingService;
import com.kvmconnect.server.clipboard.ClipboardService;
import com.kvmconnect.server.file.FileTransferService;
import com.kvmconnect.server.session.SessionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class KvmController {
    private final PairingService pairingService;
    private final SessionService sessionService;
    private final ClipboardService clipboardService;
    private final FileTransferService fileTransferService;

    public KvmController(PairingService pairingService, SessionService sessionService, ClipboardService clipboardService, FileTransferService fileTransferService) {
        this.pairingService = pairingService;
        this.sessionService = sessionService;
        this.clipboardService = clipboardService;
        this.fileTransferService = fileTransferService;
    }

    @PostMapping("/pair")
    PairingResponse pair(@RequestBody PairingRequest request) {
        return pairingService.pair(request);
    }

    @PostMapping("/disconnect")
    void disconnect(@RequestHeader("X-Session-Token") String token) {
        sessionService.disconnect(token);
    }

    @GetMapping("/heartbeat")
    ResponseEntity<Map<String, String>> heartbeat(@RequestHeader("X-Session-Token") String token) {
        return sessionService.validate(token)
                .map(session -> ResponseEntity.ok(Map.of("status", "online", "deviceId", session.deviceId())))
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("status", "expired")));
    }

    @GetMapping("/clipboard")
    String clipboard() {
        return clipboardService.getText();
    }

    @PutMapping("/clipboard")
    void clipboard(@RequestBody String text) {
        clipboardService.setText(text);
    }

    @PostMapping("/files")
    Map<String, String> upload(@RequestPart("metadata") FileTransferRequest request, @RequestPart("file") MultipartFile file) throws IOException {
        return Map.of("path", fileTransferService.store(request, file.getBytes()).toString());
    }
}

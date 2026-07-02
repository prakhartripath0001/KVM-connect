package com.kvmconnect.server.clipboard;

import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
public class ClipboardService {
    private final AtomicReference<String> text = new AtomicReference<>("");

    public String getText() {
        return text.get();
    }

    public void setText(String value) {
        text.set(value == null ? "" : value);
    }
}

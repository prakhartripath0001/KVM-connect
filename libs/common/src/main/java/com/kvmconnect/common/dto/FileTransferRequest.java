package com.kvmconnect.common.dto;

public record FileTransferRequest(String fileName, long size, String checksumSha256) {
}

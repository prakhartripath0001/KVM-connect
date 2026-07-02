package com.kvmconnect.common.crypto;

import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class AesGcmCipherTest {
    @Test
    void roundTripsPlaintext() {
        byte[] plaintext = "hello kvm".getBytes(StandardCharsets.UTF_8);
        SecretKey key = AesGcmCipher.newKey();
        byte[] encrypted = AesGcmCipher.encrypt(key, plaintext);

        byte[] decrypted = AesGcmCipher.decrypt(key, encrypted);
        assertArrayEquals(plaintext, decrypted);
    }
}

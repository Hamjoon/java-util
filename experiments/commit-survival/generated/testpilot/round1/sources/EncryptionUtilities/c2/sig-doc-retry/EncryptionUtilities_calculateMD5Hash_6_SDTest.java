package com.cedarsoftware.util;

import com.cedarsoftware.util.EncryptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link EncryptionUtilities#calculateMD5Hash(byte[])}.
 */
public class EncryptionUtilities_calculateMD5Hash_6_SDTest {

    @Test
    public void testCalculateMD5Hash() {
        // Known MD5 for "hello world"
        byte[] helloWorld = "hello world".getBytes(StandardCharsets.UTF_8);
        String expectedHelloWorld = "5eb63bbbe01eeed093cb22bb8f5acdc3";
        String actualHelloWorld = EncryptionUtilities.calculateMD5Hash(helloWorld);
        // EncryptionUtilities returns the hash in upper‑case; normalise to lower‑case for comparison
        assertEquals("MD5 hash of \"hello world\" should match the known value",
                     expectedHelloWorld,
                     actualHelloWorld.toLowerCase());

        // Known MD5 for an empty byte array
        byte[] empty = new byte[0];
        String expectedEmpty = "d41d8cd98f00b204e9800998ecf8427e";
        String actualEmpty = EncryptionUtilities.calculateMD5Hash(empty);
        assertEquals("MD5 hash of an empty array should match the known value",
                     expectedEmpty,
                     actualEmpty.toLowerCase());
    }
}

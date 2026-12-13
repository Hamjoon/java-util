package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;

import static org.junit.Assert.*;

public class IOUtilities_transfer_8_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange: create a temporary file with known content -----
        File tempFile = File.createTempFile("ioUtilTest", ".tmp");
        tempFile.deleteOnExit();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        try (FileOutputStream fos = new FileOutputStream(tempFile)) {
            fos.write(expected);
        }

        // ----- act: transfer the file to a ByteArrayOutputStream -----
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        IOUtilities.transfer(tempFile, baos);

        // ----- assert: the output matches the file content -----
        byte[] actual = baos.toByteArray();
        assertArrayEquals("Transferred bytes must equal source file bytes", expected, actual);

        // ----- assert: the output stream is still usable (not closed) -----
        baos.write("extra".getBytes("UTF-8"));
        assertEquals("extra".length(), baos.size() - actual.length);

        // ----- assert: null file argument throws an exception -----
        try {
            // Cast null to File to disambiguate the overloaded method call
            IOUtilities.transfer((File) null, new ByteArrayOutputStream());
            fail("Expected an exception when file argument is null");
        } catch (Exception e) {
            // Convention.throwIfNull typically throws IllegalArgumentException or NullPointerException
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        // ----- assert: null output stream argument throws an exception -----
        try {
            IOUtilities.transfer(tempFile, (OutputStream) null);
            fail("Expected an exception when output stream argument is null");
        } catch (Exception e) {
            assertTrue("Exception should be IllegalArgumentException or NullPointerException",
                    e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }

        // Clean up
        Files.deleteIfExists(tempFile.toPath());
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- 1. Normal copy & flush verification -----
        // Create a temporary file with known content
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "Hello Cedar Software!".getBytes("UTF-8");
        Files.write(tempFile.toPath(), expected);

        // Use a spy around a real ByteArrayOutputStream to capture writes and verify flush()
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // Perform the transfer
        IOUtilities.transfer(tempFile, spyOut);

        // Verify that the output stream was flushed exactly once
        Mockito.verify(spyOut, Mockito.times(1)).flush();

        // Verify that the data written matches the source file content
        assertArrayEquals("The transferred bytes must match the source file", expected, realOut.toByteArray());

        // ----- 2. Null file argument -----
        try {
            // Cast null to File to disambiguate the overloaded method call
            IOUtilities.transfer((File) null, spyOut);
            fail("Expected an exception when file argument is null");
        } catch (Exception e) {
            // Convention.throwIfNull typically throws NullPointerException or IllegalArgumentException
            assertTrue("Exception should be NPE or IAE for null file",
                    e instanceof NullPointerException || e instanceof IllegalArgumentException);
        }

        // ----- 3. Null OutputStream argument -----
        try {
            IOUtilities.transfer(tempFile, null);
            fail("Expected an exception when OutputStream argument is null");
        } catch (Exception e) {
            assertTrue("Exception should be NPE or IAE for null OutputStream",
                    e instanceof NullPointerException || e instanceof IllegalArgumentException);
        }
    }
}

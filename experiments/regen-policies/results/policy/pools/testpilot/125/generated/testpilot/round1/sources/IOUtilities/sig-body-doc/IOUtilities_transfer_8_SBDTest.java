package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, java.io.OutputStream)}.
 */
public class IOUtilities_transfer_8_SBDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        File tempFile = File.createTempFile("ioUtilTest", ".tmp");
        tempFile.deleteOnExit();
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Files.write(tempFile.toPath(), expected);

        // Spy on a ByteArrayOutputStream to verify flush/close interactions
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        ByteArrayOutputStream outSpy = Mockito.spy(realOut);

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(tempFile, outSpy);

        // ----- Assert ---------------------------------------------------------
        // Verify that the output stream was flushed exactly once
        Mockito.verify(outSpy, Mockito.times(1)).flush();

        // Verify that the output stream was NOT closed by the method
        Mockito.verify(outSpy, Mockito.never()).close();

        // Verify that the transferred bytes match the source file's bytes
        byte[] actual = outSpy.toByteArray();
        assertThat("Transferred bytes should equal source file bytes", actual, is(expected));
    }
}

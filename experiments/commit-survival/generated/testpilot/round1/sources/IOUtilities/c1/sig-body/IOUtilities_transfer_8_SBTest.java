package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/**
 * Tests for {@link IOUtilities#transfer(File, OutputStream)}.
 */
public class IOUtilities_transfer_8_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange – create a temporary file with known content
        File tempFile = File.createTempFile("ioUtilTest", ".txt");
        tempFile.deleteOnExit();
        byte[] expected = "Hello, Cedar!".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile.toPath(), expected);

        // Use a spy so we can verify that flush() is invoked
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(baos);

        // Act – transfer the file contents to the output stream
        IOUtilities.transfer(tempFile, spyOut);

        // Assert – the output stream received exactly the file's bytes
        assertArrayEquals("The transferred bytes must match the file content",
                expected, baos.toByteArray());

        // Verify that flush() was called exactly once (the method always flushes)
        Mockito.verify(spyOut, Mockito.times(1)).flush();

        // The method does NOT close the provided OutputStream; writing after transfer should succeed
        try {
            spyOut.write("extra".getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            fail("OutputStream should remain open after transfer, but an exception was thrown: " + e);
        }
    }
}

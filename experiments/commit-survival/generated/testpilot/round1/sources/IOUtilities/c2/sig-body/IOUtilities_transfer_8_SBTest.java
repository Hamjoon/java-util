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
        // Arrange: create a temporary file with known content
        byte[] expected = "Hello, world! – testing IOUtilities.transfer".getBytes(StandardCharsets.UTF_8);
        File tempFile = File.createTempFile("ioUtilitiesTest", ".tmp");
        tempFile.deleteOnExit();
        Files.write(tempFile.toPath(), expected);

        // Use a spy to verify that flush() is invoked
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // Act: transfer the file contents to the output stream
        IOUtilities.transfer(tempFile, spyOut);

        // Assert: the output stream received exactly the file's bytes
        assertArrayEquals("The transferred bytes should match the file content", expected, realOut.toByteArray());

        // Verify that flush() was called exactly once (as required by the implementation)
        Mockito.verify(spyOut, Mockito.times(1)).flush();
    }
}

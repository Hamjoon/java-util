package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, java.io.OutputStream)}.
 */
public class IOUtilities_transfer_8_SBDTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello World – 12345".getBytes("UTF-8");
        Files.write(tempPath, expected);
        File sourceFile = tempPath.toFile();

        // Use a spy on ByteArrayOutputStream to verify flush/close behavior
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        ByteArrayOutputStream outSpy = Mockito.spy(realOut);

        // Act: transfer the file contents to the spied output stream
        IOUtilities.transfer(sourceFile, outSpy);

        // Assert: the output stream received exactly the same bytes
        assertArrayEquals("The transferred bytes must match the source file bytes",
                expected, outSpy.toByteArray());

        // Verify that flush() was called exactly once and close() was never called
        Mockito.verify(outSpy, Mockito.times(1)).flush();
        Mockito.verify(outSpy, Mockito.never()).close();

        // Cleanup
        Files.deleteIfExists(tempPath);
    }
}

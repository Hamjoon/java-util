package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class IOUtilities_transfer_8_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello World – 12345".getBytes("UTF-8");
        Files.write(tempPath, expected, StandardOpenOption.WRITE);
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // Use a ByteArrayOutputStream wrapped in a Mockito spy to verify interactions
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // Act: transfer the file contents to the spied OutputStream
        IOUtilities.transfer(tempFile, spyOut);

        // Assert: the bytes written match the original file content
        assertArrayEquals("The transferred bytes must equal the source file bytes",
                expected, realOut.toByteArray());

        // Verify that flush() was called exactly once
        Mockito.verify(spyOut, Mockito.times(1)).flush();

        // Verify that close() was never called (the contract says it should not be closed)
        Mockito.verify(spyOut, Mockito.never()).close();
    }
}

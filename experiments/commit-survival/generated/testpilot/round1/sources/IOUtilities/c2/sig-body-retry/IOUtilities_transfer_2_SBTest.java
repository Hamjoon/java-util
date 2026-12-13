package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_2_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        Path tempFile = Files.createTempFile("ioUtilitiesTest", ".txt");
        byte[] expected = "Hello Cedar!".getBytes(StandardCharsets.UTF_8);
        Files.write(tempFile, expected);
        File file = tempFile.toFile();

        // Mock a URLConnection that returns a ByteArrayOutputStream
        ByteArrayOutputStream connectionOut = new ByteArrayOutputStream();
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(connectionOut);

        // Mock the TransferCallback and capture the total transferred bytes
        TransferCallback mockCallback = mock(TransferCallback.class);
        final long[] totalTransferred = new long[1];
        doAnswer(invocation -> {
            long bytes = invocation.getArgument(0, Long.class);
            totalTransferred[0] += bytes;
            return null;
        }).when(mockCallback).transferred(anyLong());

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(file, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // Verify that the data written to the connection matches the file content
        assertArrayEquals("The bytes written to the URLConnection must equal the file bytes",
                expected, connectionOut.toByteArray());

        // Verify that the callback was invoked at least once
        verify(mockCallback, atLeastOnce()).transferred(anyLong());

        // Verify that the total number of bytes reported via the callback equals the file size
        assertEquals("The total number of bytes reported via the callback must equal the file size",
                file.length(), totalTransferred[0]);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tests for {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with known content
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        byte[] expected = "Hello, world! This is test data.".getBytes("UTF-8");
        Files.write(tempPath, expected);
        File sourceFile = tempPath.toFile();

        // mock a URLConnection that returns a ByteArrayOutputStream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream outStream = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(outStream);
        // setDoOutput may be called inside the method – stub it out
        Mockito.doNothing().when(mockConn).setDoOutput(Mockito.anyBoolean());

        // mock a TransferCallback that never cancels
        IOUtilities.TransferCallback mockCallback = Mockito.mock(IOUtilities.TransferCallback.class);
        Mockito.when(mockCallback.isCancelled()).thenReturn(false);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, mockConn, mockCallback);

        // ----- assert ---------------------------------------------------------
        // the data written to the connection must equal the file content
        assertArrayEquals("The bytes written to the URLConnection must match the source file",
                expected, outStream.toByteArray());

        // the callback must have been invoked at least once
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
                .bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // capture all callback invocations and ensure the total transferred equals file size
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(mockCallback, Mockito.atLeastOnce())
                .bytesTransferred(bytesCaptor.capture(), countCaptor.capture());

        int totalTransferred = 0;
        for (int count : countCaptor.getAllValues()) {
            totalTransferred += count;
        }
        assertEquals("The sum of bytes reported by the callback must equal the file length",
                expected.length, totalTransferred);

        // clean up the temporary file
        Files.deleteIfExists(tempPath);
    }
}

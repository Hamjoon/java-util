package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_2_SDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a temporary file with known content
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        Path tempPath = Files.createTempFile("ioUtilTest", ".txt");
        Files.write(tempPath, expected);
        File sourceFile = tempPath.toFile();
        sourceFile.deleteOnExit();

        // Mock a URLConnection that returns a controllable OutputStream
        URLConnection mockConn = mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // Mock a TransferCallback – the method is void, so no need to stub a return value
        TransferCallback mockCallback = mock(TransferCallback.class);
        // (Optional) make the mock do nothing – this is the default behaviour for void methods
        doNothing().when(mockCallback).progress(anyLong(), anyLong());

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(sourceFile, mockConn, mockCallback);

        // ----- Assert --------------------------------------------------------
        // 1. The data written to the connection's output stream matches the file content
        byte[] actual = capturedOut.toByteArray();
        assertArrayEquals(
                "The bytes transferred to the URLConnection must match the source file",
                expected, actual);

        // 2. The callback was invoked at least once with the correct total size
        ArgumentCaptor<Long> transferredCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> totalCaptor = ArgumentCaptor.forClass(Long.class);
        verify(mockCallback, atLeastOnce()).progress(transferredCaptor.capture(),
                                                    totalCaptor.capture());

        // The final progress call should report the full file length
        long finalTransferred = transferredCaptor.getValue();
        long finalTotal = totalCaptor.getValue();
        assertThat(finalTransferred, is((long) expected.length));
        assertThat(finalTotal, is((long) expected.length));

        // 3. No cancellation was requested – the callback never receives a negative transferred value
        verify(mockCallback, never()).progress(eq(-1L), anyLong());
    }
}

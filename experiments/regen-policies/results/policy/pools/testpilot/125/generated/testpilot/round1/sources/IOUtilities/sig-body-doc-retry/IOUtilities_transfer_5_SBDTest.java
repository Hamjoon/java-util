package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, OutputStream, TransferCallback)}.
 */
public class IOUtilities_transfer_5_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Create a payload larger than the internal buffer (default 8192) to force
        // multiple read/write loops.
        final int payloadSize = 20_000;
        byte[] payload = new byte[payloadSize];
        for (int i = 0; i < payloadSize; i++) {
            payload[i] = (byte) (i % 256);
        }

        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Mock the TransferCallback
        IOUtilities.TransferCallback cb = Mockito.mock(IOUtilities.TransferCallback.class);
        // First call to isCancelled() returns false, second call returns true → cancel after first chunk.
        Mockito.when(cb.isCancelled()).thenReturn(false, true);
        // bytesTransferred does nothing (void), we just want to capture its arguments.
        // ---------------------------------------------------------------------

        // ----- Act -----------------------------------------------------------
        IOUtilities.transfer(in, out, cb);
        // ---------------------------------------------------------------------

        // ----- Assert --------------------------------------------------------
        // The output should contain only the first chunk (the internal buffer size).
        // IOUtilities uses a private static final int TRANSFER_BUFFER = 8192;
        // We reflectively obtain that value to keep the test robust.
        java.lang.reflect.Field field = IOUtilities.class.getDeclaredField("TRANSFER_BUFFER");
        field.setAccessible(true);
        int bufferSize = (int) field.get(null);

        assertThat("Output length should equal one buffer size due to cancellation",
                out.size(), Matchers.equalTo(bufferSize));

        // Verify that the bytes written match the first bufferSize bytes of the payload.
        byte[] expectedFirstChunk = new byte[bufferSize];
        System.arraycopy(payload, 0, expectedFirstChunk, 0, bufferSize);
        assertArrayEquals("First chunk of data should be transferred correctly",
                expectedFirstChunk, out.toByteArray());

        // Verify that the callback was invoked exactly once with the correct arguments.
        ArgumentCaptor<byte[]> bytesCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        Mockito.verify(cb, Mockito.times(1)).bytesTransferred(bytesCaptor.capture(), countCaptor.capture());

        assertThat("Callback count argument should equal buffer size",
                countCaptor.getValue(), Matchers.equalTo(bufferSize));

        // The buffer passed to the callback may be larger than the count; we only assert that
        // the first 'count' bytes match the expected data.
        byte[] callbackBuffer = bytesCaptor.getValue();
        assertNotNull("Callback buffer must not be null", callbackBuffer);
        assertThat("Callback buffer length must be at least the count",
                callbackBuffer.length, Matchers.greaterThanOrEqualTo(bufferSize));
        for (int i = 0; i < bufferSize; i++) {
            assertEquals("Callback buffer content must match transferred data at index " + i,
                    expectedFirstChunk[i], callbackBuffer[i]);
        }

        // Verify that isCancelled() was consulted at least twice (once after first chunk,
        // once after the second read attempt which never occurs because we break).
        Mockito.verify(cb, Mockito.atLeast(2)).isCancelled();
        // ---------------------------------------------------------------------
    }
}

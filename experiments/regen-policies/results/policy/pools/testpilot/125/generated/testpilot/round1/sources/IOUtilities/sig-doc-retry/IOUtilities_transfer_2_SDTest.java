package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SDTest {

    /**
     * Simple {@link TransferCallback} implementation that records the progress
     * values it receives.  It always returns {@code true} so the transfer
     * continues until completion.
     */
    private static class RecordingCallback implements TransferCallback {
        private final List<Long> bytesTransferred = new ArrayList<>();
        private final List<Long> totalBytes = new ArrayList<>();

        @Override
        public boolean progress(long bytes, long total) {
            bytesTransferred.add(bytes);
            totalBytes.add(total);
            return true;               // always continue
        }

        List<Long> getBytesTransferred() {
            return bytesTransferred;
        }

        List<Long> getTotalBytes() {
            return totalBytes;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // ----- arrange -------------------------------------------------------
        // create a temporary file with known content
        File source = File.createTempFile("ioUtilTest", ".txt");
        source.deleteOnExit();
        String payload = "Hello World – testing IOUtilities.transfer";
        try (Writer w = new OutputStreamWriter(new FileOutputStream(source), StandardCharsets.UTF_8)) {
            w.write(payload);
        }
        long expectedLength = source.length();

        // mock a URLConnection that supplies a ByteArrayOutputStream as its output stream
        ByteArrayOutputStream outCapture = new ByteArrayOutputStream();
        URLConnection mockConn = org.mockito.Mockito.mock(URLConnection.class);
        org.mockito.Mockito.when(mockConn.getOutputStream()).thenReturn(outCapture);

        // use a real callback implementation that records progress
        RecordingCallback callback = new RecordingCallback();

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(source, mockConn, callback);

        // ----- assert ---------------------------------------------------------
        // 1. The data written to the connection matches the source file content
        String transferred = outCapture.toString(StandardCharsets.UTF_8.name());
        assertThat("Transferred payload must equal original file content", transferred, is(payload));

        // 2. The callback was invoked at least once and the final call reported the full length
        List<Long> bytesList = callback.getBytesTransferred();
        List<Long> totalList = callback.getTotalBytes();

        assertThat("Callback should be invoked at least once", bytesList, is(not(empty())));

        // the last reported bytes transferred should equal the file length
        Long lastBytes = bytesList.get(bytesList.size() - 1);
        assertThat("Callback should report full file length on final call", lastBytes, is(expectedLength));

        // every totalBytes argument reported should be the same as expectedLength
        for (Long total : totalList) {
            assertThat("Callback totalBytes argument must be constant", total, is(expectedLength));
        }
    }
}

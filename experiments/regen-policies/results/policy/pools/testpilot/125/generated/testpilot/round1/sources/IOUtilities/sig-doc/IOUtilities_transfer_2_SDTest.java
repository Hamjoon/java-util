package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;

import java.io.*;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

/**
 * Tests {@link IOUtilities#transfer(File, URLConnection, TransferCallback)}.
 */
public class IOUtilities_transfer_2_SDTest {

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
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(outCapture);

        // mock a TransferCallback that always returns true (continue) and capture calls
        TransferCallback mockCb = Mockito.mock(TransferCallback.class);
        Mockito.when(mockCb.progress(Mockito.anyLong(), Mockito.eq(expectedLength))).thenReturn(true);
        // let any other call also return true
        Mockito.when(mockCb.progress(Mockito.anyLong(), Mockito.anyLong())).thenReturn(true);

        // ----- act -----------------------------------------------------------
        IOUtilities.transfer(source, mockConn, mockCb);

        // ----- assert ---------------------------------------------------------
        // 1. The data written to the connection matches the source file content
        String transferred = outCapture.toString(StandardCharsets.UTF_8.name());
        assertThat("Transferred payload must equal original file content", transferred, is(payload));

        // 2. The callback was invoked at least once and the final call reported the full length
        ArgumentCaptor<Long> bytesCaptor = ArgumentCaptor.forClass(Long.class);
        ArgumentCaptor<Long> totalCaptor = ArgumentCaptor.forClass(Long.class);
        Mockito.verify(mockCb, Mockito.atLeastOnce()).progress(bytesCaptor.capture(), totalCaptor.capture());

        // the last reported bytes transferred should equal the file length
        Long lastBytes = bytesCaptor.getAllValues()
                                    .get(bytesCaptor.getAllValues().size() - 1);
        assertThat("Callback should report full file length on final call", lastBytes, is(expectedLength));

        // every totalBytes argument reported should be the same as expectedLength
        for (Long total : totalCaptor.getAllValues()) {
            assertThat("Callback totalBytes argument must be constant", total, is(expectedLength));
        }
    }
}

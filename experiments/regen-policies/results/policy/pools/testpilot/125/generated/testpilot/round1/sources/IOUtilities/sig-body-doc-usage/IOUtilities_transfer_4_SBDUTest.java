package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities.TransferCallback;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.concurrent.atomic.AtomicInteger;

public class IOUtilities_transfer_4_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // ----- Prepare test data -------------------------------------------------
        byte[] payload = ("Hello World! ".repeat(1000)).getBytes("UTF-8");
        InputStream source = new ByteArrayInputStream(payload);
        File destFile = File.createTempFile("ioUtilTest", ".tmp");
        destFile.deleteOnExit();

        // ----- Mock a normal callback (no cancellation) -------------------------
        TransferCallback normalCb = Mockito.mock(TransferCallback.class);
        AtomicInteger transferredBytes = new AtomicInteger(0);
        Mockito.doAnswer((Answer<Void>) inv -> {
            byte[] buf = inv.getArgument(0);
            int cnt = inv.getArgument(1);
            transferredBytes.addAndGet(cnt);
            return null;
        }).when(normalCb).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());
        Mockito.when(normalCb.isCancelled()).thenReturn(false);

        // ----- Perform the transfer ------------------------------------------------
        IOUtilities.transfer(source, destFile, normalCb);

        // ----- Verify file content ------------------------------------------------
        byte[] written = Files.readAllBytes(destFile.toPath());
        assertArrayEquals("File content must match source payload", payload, written);
        assertEquals("Callback must have been notified of the total byte count",
                payload.length, transferredBytes.get());

        // ----- Now test cancellation behaviour ------------------------------------
        // Reset source (ByteArrayInputStream is exhausted)
        source = new ByteArrayInputStream(payload);
        File cancelFile = File.createTempFile("ioUtilCancelTest", ".tmp");
        cancelFile.deleteOnExit();

        TransferCallback cancelCb = Mockito.mock(TransferCallback.class);
        AtomicInteger cancelTransferred = new AtomicInteger(0);
        AtomicInteger isCancelledCalls = new AtomicInteger(0);

        // First call to isCancelled returns false, subsequent calls return true
        Mockito.when(cancelCb.isCancelled()).thenAnswer((Answer<Boolean>) inv -> {
            return isCancelledCalls.incrementAndGet() > 1;
        });

        Mockito.doAnswer((Answer<Void>) inv -> {
            byte[] buf = inv.getArgument(0);
            int cnt = inv.getArgument(1);
            cancelTransferred.addAndGet(cnt);
            return null;
        }).when(cancelCb).bytesTransferred(Mockito.any(byte[].class), Mockito.anyInt());

        // Perform transfer – it should stop once cancellation is reported
        IOUtilities.transfer(source, cancelFile, cancelCb);

        // Verify that the file size is smaller than the full payload (i.e., cancelled)
        long writtenSize = Files.size(cancelFile.toPath());
        assertThat("Cancelled transfer should write fewer bytes than the source",
                writtenSize, lessThan((long) payload.length));

        // Verify that the callback was consulted for cancellation
        Mockito.verify(cancelCb, atLeastOnce()).isCancelled();
        // Verify that at least one bytesTransferred call happened before cancellation
        assertTrue("Callback should have received at least one bytesTransferred call",
                cancelTransferred.get() > 0);
    }
}

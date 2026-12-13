package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_close_Test {

    @Test
    void closeDoesNotThrowAndLeavesStateUnchanged() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // Arrange – write a known sequence of bytes.
        byte[] original = "CloseTest".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(original));
        int sizeBefore = stream.size();
        byte[] bufferBefore = stream.toByteArray();
        // Act – invoke close().
        assertDoesNotThrow(stream::close, "close() should not throw any exception");
        // Assert – state must be identical.
        assertEquals(sizeBefore, stream.size(), "Size after close() should be unchanged");
        assertArrayEquals(bufferBefore, stream.toByteArray(), "Buffer contents after close() should be unchanged");
    }

    @Test
    void multipleCloseCallsAreIdempotent() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // Write a single byte to have a non‑empty stream.
        assertDoesNotThrow(() -> stream.write(0x5A));
        // First close – should succeed.
        assertDoesNotThrow(stream::close, "First close() should not throw");
        // Capture state after first close.
        int sizeAfterFirstClose = stream.size();
        byte[] bufferAfterFirstClose = stream.toByteArray();
        // Second close – also should succeed and not modify state.
        assertDoesNotThrow(stream::close, "Second close() should not throw");
        assertEquals(sizeAfterFirstClose, stream.size(), "Size after second close() should remain unchanged");
        assertArrayEquals(bufferAfterFirstClose, stream.toByteArray(), "Buffer after second close() should remain unchanged");
    }

    @Test
    void closeOnNewStreamLeavesUsableForSubsequentWrites() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // Close an empty stream – must not throw.
        assertDoesNotThrow(stream::close, "close() on a fresh stream should not throw");
        // Verify the stream still accepts writes.
        assertDoesNotThrow(() -> stream.write(new byte[] { 1, 2, 3 }));
        assertEquals(3, stream.size(), "Stream should contain three bytes after write");
    }

    @Test
    void closeAfterWriteLeavesBufferUnchangedAndAllowsFurtherWrites() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = "Initial".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(data));
        int sizeBeforeClose = stream.size();
        byte[] bufferBeforeClose = stream.toByteArray();
        assertDoesNotThrow(stream::close, "close() after write should not throw");
        // State must be unchanged.
        assertEquals(sizeBeforeClose, stream.size(), "Size must stay the same after close()");
        assertArrayEquals(bufferBeforeClose, stream.toByteArray(), "Buffer must stay the same after close()");
        // Additional writes must still work.
        byte[] more = "More".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(more));
        assertEquals(sizeBeforeClose + more.length, stream.size(), "Size should reflect additional bytes after close()");
    }

    @Test
    void closeAfterResetLeavesEmptyStreamUsable() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertDoesNotThrow(() -> stream.write("data".getBytes(StandardCharsets.UTF_8)));
        // Reset clears the buffer.
        stream.reset();
        assertEquals(0, stream.size(), "Size after reset must be zero");
        // Close must be a no‑op.
        assertDoesNotThrow(stream::close, "close() after reset should not throw");
        assertEquals(0, stream.size(), "Size must remain zero after close()");
        // Stream must still accept new data.
        assertDoesNotThrow(() -> stream.write("new".getBytes(StandardCharsets.UTF_8)));
        assertEquals(3, stream.size(), "Stream should accept writes after close()");
    }

    @Test
    void resetAfterCloseWorksAndStreamRemainsWritable() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertDoesNotThrow(() -> stream.write("payload".getBytes(StandardCharsets.UTF_8)));
        // Close first.
        assertDoesNotThrow(stream::close, "First close() should not throw");
        // Reset after close.
        stream.reset();
        assertEquals(0, stream.size(), "Size after reset should be zero even after close()");
        // New writes must succeed.
        assertDoesNotThrow(() -> stream.write(new byte[] { 9, 8, 7 }));
        assertEquals(3, stream.size(), "Stream should be writable after reset following close()");
    }

    @Test
    void closeAfterLargeBufferExpansionDoesNotAffectCapacityOrWritability() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // Write 10,000 bytes to trigger buffer growth.
        byte[] large = new byte[10_000];
        Arrays.fill(large, (byte) 0x1A);
        assertDoesNotThrow(() -> stream.write(large));
        int sizeBeforeClose = stream.size();
        assertTrue(sizeBeforeClose >= 10_000, "Stream size should reflect large write");
        // Close – should be a no‑op.
        assertDoesNotThrow(stream::close, "close() after large write should not throw");
        // Verify size unchanged.
        assertEquals(sizeBeforeClose, stream.size(), "Size must stay the same after close()");
        // Additional writes must still be possible.
        byte[] extra = "extra".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(extra));
        assertEquals(sizeBeforeClose + extra.length, stream.size(), "Size must increase after further writes post‑close");
    }

    @Test
    void closeAfterWriteToDoesNotAffectTransferredDataAndKeepsStreamWritable() throws IOException {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] payload = "TransferMe".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(payload));
        // Destination stream to capture data.
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        // writeTo should copy current contents.
        assertDoesNotThrow(() -> stream.writeTo(target), "writeTo should not throw");
        assertArrayEquals(payload, target.toByteArray(), "Data written to target must match source buffer");
        // Close the FastByteArrayOutputStream.
        assertDoesNotThrow(stream::close, "close() after writeTo should not throw");
        // Verify that the target data remains unchanged.
        assertArrayEquals(payload, target.toByteArray(), "Target data must stay unchanged after close()");
        // Stream must still accept new writes.
        byte[] more = "MoreData".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(more));
        assertEquals(payload.length + more.length, stream.size(), "Stream size must reflect additional data after close()");
    }

    @Test
    void closeAfterToByteArrayDoesNotChangeReturnedArrayAndStreamRemainsWritable() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = "Snapshot".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(data));
        // Capture snapshot.
        byte[] snapshot = stream.toByteArray();
        assertArrayEquals(data, snapshot, "Initial snapshot must match written data");
        // Close – no‑op.
        assertDoesNotThrow(stream::close, "close() after toByteArray should not throw");
        // Snapshot must stay identical.
        assertArrayEquals(data, snapshot, "Snapshot must remain unchanged after close()");
        // Further writes must affect the stream but not the old snapshot.
        byte[] more = "More".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(more));
        assertEquals(data.length + more.length, stream.size(), "Stream size must reflect new data after close()");
        assertFalse(Arrays.equals(snapshot, stream.toByteArray()), "New toByteArray() must differ from the old snapshot");
    }

    @Test
    void closeAfterToStringDoesNotAffectStringRepresentationAndStreamIsStillUsable() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        String text = "Hello世界";
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(bytes));
        // Capture string representation.
        String before = stream.toString();
        assertEquals(text, before, "toString() must reflect written UTF‑8 text");
        // Close – no‑op.
        assertDoesNotThrow(stream::close, "close() after toString should not throw");
        // String must stay the same.
        assertEquals(text, stream.toString(), "String representation must be unchanged after close()");
        // Append more data.
        String extra = "追加";
        byte[] extraBytes = extra.getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(extraBytes));
        // New string must include both parts.
        String after = stream.toString();
        assertEquals(text + extra, after, "toString() after further writes must contain concatenated content");
    }

    @Test
    void closeAfterWriteBytesKeepsBufferAndAllowsFurtherWrites() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] first = { 0x01, 0x02, 0x03 };
        assertDoesNotThrow(() -> stream.writeBytes(first));
        // Verify initial state.
        assertEquals(first.length, stream.size(), "Size after writeBytes must match input length");
        assertArrayEquals(first, stream.toByteArray(), "Buffer must contain the bytes written via writeBytes");
        // Close – no‑op.
        assertDoesNotThrow(stream::close, "close() after writeBytes should not throw");
        // Additional write.
        byte[] second = { 0x0A };
        assertDoesNotThrow(() -> stream.write(second[0]));
        assertEquals(first.length + 1, stream.size(), "Size must increase after write following close()");
    }

    @Test
    void interleavedOperationsMaintainCorrectStateAndNeverThrow() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // Step 1: write A
        byte[] a = "A".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(a));
        assertEquals(1, stream.size());
        // Step 2: close
        assertDoesNotThrow(stream::close);
        assertEquals(1, stream.size());
        // Step 3: write B
        byte[] b = "B".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(b));
        assertEquals(2, stream.size());
        // Step 4: reset
        stream.reset();
        assertEquals(0, stream.size());
        // Step 5: write C
        byte[] c = "C".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(c));
        assertEquals(1, stream.size());
        // Step 6: close
        assertDoesNotThrow(stream::close);
        assertEquals(1, stream.size());
        // Step 7: write D
        byte[] d = "D".getBytes(StandardCharsets.UTF_8);
        assertDoesNotThrow(() -> stream.write(d));
        assertEquals(2, stream.size());
        // Final verification of content order: C then D
        byte[] expected = "CD".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, stream.toByteArray(), "Final buffer must contain 'C' followed by 'D'");
    }

    @Test
    void idempotentCloseAfterVariousStateChanges() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // Write initial data.
        assertDoesNotThrow(() -> stream.write("init".getBytes(StandardCharsets.UTF_8)));
        // First close.
        assertDoesNotThrow(stream::close);
        int sizeAfterFirstClose = stream.size();
        byte[] bufferAfterFirstClose = stream.toByteArray();
        // writeTo to another stream.
        ByteArrayOutputStream dummy = new ByteArrayOutputStream();
        assertDoesNotThrow(() -> stream.writeTo(dummy));
        // Second close.
        assertDoesNotThrow(stream::close);
        assertEquals(sizeAfterFirstClose, stream.size(), "Size must stay unchanged after second close");
        assertArrayEquals(bufferAfterFirstClose, stream.toByteArray(), "Buffer must stay unchanged after second close");
        // Reset and writeBytes.
        stream.reset();
        assertEquals(0, stream.size());
        byte[] extra = { 0x55, 0x66 };
        assertDoesNotThrow(() -> stream.writeBytes(extra));
        assertEquals(extra.length, stream.size());
        // Third close.
        assertDoesNotThrow(stream::close);
        assertEquals(extra.length, stream.size(), "Size must stay unchanged after third close");
        assertArrayEquals(extra, stream.toByteArray(), "Buffer must stay unchanged after third close");
        // Final write to ensure usability.
        assertDoesNotThrow(() -> stream.write(0x77));
        assertEquals(extra.length + 1, stream.size(), "Stream must still be writable after multiple closes");
    }
}

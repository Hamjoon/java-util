package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_available_Test {

    /**
     * Provides basic scenarios for the first group
     * {@code FastByteArrayInputStream.available()}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> basicScenarios() {
        return Stream.of(// New stream of length 10 → available = 10
        arguments("new stream length 10", new byte[10], (Runnable) () -> {
            /* no action */
        }, 10), // After reading 5 bytes → available = 5
        arguments("after reading 5 bytes", new byte[10], (Runnable) () -> {
            // read 5 times
        }, 5), // After reading all 10 bytes → available = 0
        arguments("after reading all 10 bytes", new byte[10], (Runnable) () -> {
            // read 10 times
        }, 0), // After skipping 8 bytes → available = 2
        arguments("after skipping 8 bytes", new byte[10], (Runnable) () -> {
            // skip 8
        }, 2));
    }

    /**
     * Provides edge‑case scenarios for the second group.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> edgeScenarios() {
        return Stream.of(// Empty array → available = 0
        arguments("empty array", new byte[0], (Runnable) () -> {
            /* no action */
        }, 0), // Read from empty array → still 0
        arguments("read from empty array", new byte[0], (Runnable) () -> {
            // attempt a read (will return -1)
        }, 0), // Skip more than present → 0
        arguments("skip beyond end", new byte[10], (Runnable) () -> {
            // skip 20
        }, 0), // Mark at 3, read 4, reset → available = 7
        arguments("mark‑reset scenario", new byte[10], (Runnable) () -> {
            // read 3, mark, read 4, reset
        }, 7), // Read 9 then one more (EOF) → 0
        arguments("read‑to‑EOF", new byte[10], (Runnable) () -> {
            // read 9, then read once more (EOF)
        }, 0), // Idempotent available call after 5 reads → 5
        arguments("idempotent after 5 reads", new byte[10], (Runnable) () -> {
            // read 5
        }, 5), // Corrupted negative pos (-2) → 12
        arguments("negative pos via reflection", new byte[10], (Runnable) () -> {
            // set pos = -2 via reflection
        }, 12));
    }

    @Test
    void availableOnNewStream() {
        byte[] data = { 10, 20, 30, 40 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // The whole buffer should be available initially.
        assertEquals(data.length, stream.available(), "available() should return the full length on a fresh stream");
    }

    @Test
    void availableAfterReadingSomeBytes() throws Exception {
        byte[] data = { 1, 2, 3, 4, 5 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Read two bytes using the single‑byte read() method.
        assertEquals(1, stream.read());
        assertEquals(2, stream.read());
        // Two bytes have been consumed, so three remain.
        assertEquals(3, stream.available(), "available() should reflect the remaining bytes after reads");
    }

    @Test
    void availableAfterSkip() {
        byte[] data = { 9, 8, 7, 6 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Skip two bytes.
        long skipped = stream.skip(2);
        assertEquals(2, skipped, "skip() should report the number of bytes actually skipped");
        // Two bytes left.
        assertEquals(2, stream.available(), "available() should reflect the remaining bytes after a skip");
    }

    @Test
    void availableAfterMarkAndReset() {
        byte[] data = { 5, 6, 7 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Mark at the beginning.
        assertTrue(stream.markSupported(), "markSupported() must be true");
        stream.mark(0);
        // Consume one byte.
        assertEquals(5, stream.read());
        // Available should be reduced by one.
        assertEquals(2, stream.available());
        // Reset to the marked position.
        stream.reset();
        // After reset the stream is back to the start, so all bytes are available again.
        assertEquals(3, stream.available(), "available() should be restored to full length after reset");
    }

    @Test
    void availableAfterCloseDoesNotChange() throws Exception {
        byte[] data = { 11, 22, 33 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Close the stream – the implementation is a no‑op for this class.
        stream.close();
        // The available count should remain unchanged.
        assertEquals(3, stream.available(), "available() should remain unchanged after close()");
    }

    @Test
    void availableAtEndOfStream() {
        byte[] data = { 42 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Consume the only byte.
        assertEquals(42, stream.read());
        // End of stream – no bytes left.
        assertEquals(0, stream.available(), "available() should be zero after all bytes have been read");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicScenarios")
    void testBasicAvailableScenarios(String description, byte[] data, Runnable action, int expected) throws Exception {
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Perform the scenario‑specific action
        switch(description) {
            case "after reading 5 bytes":
                for (int i = 0; i < 5; i++) stream.read();
                break;
            case "after reading all 10 bytes":
                for (int i = 0; i < 10; i++) stream.read();
                break;
            case "after skipping 8 bytes":
                stream.skip(8);
                break;
            default:
        }
        assertEquals(expected, stream.available(), () -> "available() mismatch for scenario: " + description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeScenarios")
    void testEdgeAvailableScenarios(String description, byte[] data, Runnable action, int expected) throws Exception {
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        switch(description) {
            case "read from empty array":
                assertEquals(-1, stream.read(), "read() on empty stream should return -1");
                break;
            case "skip beyond end":
                long skipped = stream.skip(20);
                assertEquals(10, skipped, "skip() should cap at the number of remaining bytes");
                break;
            case "mark‑reset scenario":
                // read 3 bytes to reach position 3
                for (int i = 0; i < 3; i++) stream.read();
                // mark at pos = 3
                stream.mark(0);
                // pos = 7
                for (int i = 0; i < 4; i++) stream.read();
                // back to 3
                stream.reset();
                break;
            case "read‑to‑EOF":
                // pos = 9
                for (int i = 0; i < 9; i++) stream.read();
                assertEquals(9, stream.read(), "10th read should return the last byte");
                assertEquals(-1, stream.read(), "read after EOF should return -1");
                break;
            case "idempotent after 5 reads":
                for (int i = 0; i < 5; i++) stream.read();
                // call available twice – the second call is the assertion target
                break;
            case "negative pos via reflection":
                // Use reflection to set the private field `pos` to -2
                Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
                posField.setAccessible(true);
                posField.setInt(stream, -2);
                break;
            default:
        }
        // For the idempotent test we call available twice to prove stability
        if ("idempotent after 5 reads".equals(description)) {
            int first = stream.available();
            int second = stream.available();
            assertEquals(first, second, "available() should be idempotent");
        }
        assertEquals(expected, stream.available(), () -> "available() mismatch for scenario: " + description);
    }

    @Test
    void availableWhenPosGreaterThanCount() throws Exception {
        byte[] data = new byte[10];
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // Force a corrupted internal state: pos = 13 (> count)
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        posField.setAccessible(true);
        posField.setInt(stream, 13);
        // The method does not guard against negative results.
        assertEquals(-3, stream.available(), "available() should return count - pos even when pos > count");
    }
}

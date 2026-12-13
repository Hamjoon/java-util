package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import java.util.function.Consumer;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_markSupported_Test {

    /**
     * Test data used for constructing the stream.
     */
    private static final byte[] SAMPLE_DATA = new byte[] { 10, 20, 30 };

    /**
     * Instance under test – created fresh for each test method.
     */
    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a new stream for every test to guarantee isolation.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps GC in larger test suites.
        stream = null;
    }

    /**
     * Supplies a set of actions that put the stream into different states.
     * Each action is a {@link Consumer} that receives the stream instance.
     */
//     private static Stream<Arguments> provideStreamManipulations() throws Exception {
//         return Stream.of(// 1. After invoking mark(int)
//         Arguments.of((Consumer<FastByteArrayInputStream>) s -> s.mark(5), "invoking mark(int)"), // 2. After closing the stream
//         Arguments.of((Consumer<FastByteArrayInputStream>) FastByteArrayInputStream_markSupported_Test::closeStream, "closing the stream"), // 3. After skipping some bytes
//         Arguments.of((Consumer<FastByteArrayInputStream>) FastByteArrayInputStream_markSupported_Test::skipOneByte, "skipping bytes"), // 4. After reset() without a prior mark
//         Arguments.of((Consumer<FastByteArrayInputStream>) FastByteArrayInputStream_markSupported_Test::resetStream, "resetting without a prior mark"), // 5. After mark() followed by reset()
//         Arguments.of((Consumer<FastByteArrayInputStream>) s -> {
//             s.mark(10);
//             s.reset();
//         }, "marking and then resetting"), // 6. After reading to EOF
//         Arguments.of((Consumer<FastByteArrayInputStream>) s -> {
//             while (s.read() != -1) {
//             }
//         }, // consume all bytes
//         "reading to end‑of‑file"), // 7. After calling available()
//         Arguments.of((Consumer<FastByteArrayInputStream>) FastByteArrayInputStream_markSupported_Test::callAvailable, "calling available()"), // 8. After a bulk read into a buffer
//         Arguments.of((Consumer<FastByteArrayInputStream>) s -> {
//             byte[] buf = new byte[2];
//             try {
//                 s.read(buf);
//             } catch (IOException e) {
//                 throw new RuntimeException(e);
//             }
//         }, "reading into a byte[] buffer"), // 9. After read(byte[], offset, length) with non‑zero offset/length
//         Arguments.of((Consumer<FastByteArrayInputStream>) s -> {
//             byte[] buf = new byte[5];
//             try {
//                 s.read(buf, 1, 2);
//             } catch (IOException e) {
//                 throw new RuntimeException(e);
//             }
//         }, "reading with offset/length parameters"));
//     }

    private static void callAvailable(FastByteArrayInputStream s) {
        s.available();
    }

    private static void closeStream(FastByteArrayInputStream s) {
        try {
            s.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

//     private static void skipOneByte(FastByteArrayInputStream s) {
//         try {
//             s.skip(1);
//         } catch (IOException e) {
//             throw new RuntimeException(e);
//         }
//     }

    private static void resetStream(FastByteArrayInputStream s) {
        s.reset();
    }

    @Test
    void markSupportedShouldAlwaysReturnTrue() {
        // GIVEN – a fresh FastByteArrayInputStream (already prepared in @BeforeEach)
        // WHEN
        boolean supported = stream.markSupported();
        // THEN
        assertTrue(supported, "FastByteArrayInputStream must report that mark is supported");
    }

    @Test
    void markSupportedDoesNotAlterStreamState() {
        // GIVEN
        // consume one byte, position now at index 1
        int firstByte = stream.read();
        assertEquals(10, firstByte, "First byte should match test data");
        // WHEN
        boolean supported = stream.markSupported();
        // THEN
        assertTrue(supported, "markSupported should still return true");
        // The stream position must be unchanged after calling markSupported()
        int secondByte = stream.read();
        assertEquals(20, secondByte, "Stream position must remain unchanged after markSupported()");
    }

    /**
     * Parameterized test that executes a variety of stream operations before
     * calling {@code markSupported()}.  All scenarios must still return {@code true}
     * and must not disturb the next byte to be read (unless the operation itself
     * consumes bytes, which is expected).
     */
    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("provideStreamManipulations")
    void markSupportedRemainsTrueAfterVariousOperations(Consumer<FastByteArrayInputStream> manipulator, String description) throws IOException {
        // GIVEN – the stream is already created by @BeforeEach
        manipulator.accept(stream);
        // WHEN
        boolean supported = stream.markSupported();
        // THEN
        assertTrue(supported, "After " + description + ", markSupported() must still return true");
    }

    @Test
    void markSupportedTrueForEmptyArray() {
        // GIVEN an empty backing array
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        // WHEN
        boolean supported = emptyStream.markSupported();
        // THEN
        assertTrue(supported, "Even an empty FastByteArrayInputStream must report mark support");
    }

    @Test
    void markSupportedTrueAfterHeavyReadLoad() {
        // GIVEN a large (1 MiB) byte array
        byte[] large = new byte[1024 * 1024];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        FastByteArrayInputStream largeStream = new FastByteArrayInputStream(large);
        // WHEN – perform many read() calls (e.g., 10 000 reads)
        for (int i = 0; i < 10_000; i++) {
            int val = largeStream.read();
            assertNotEquals(-1, val, "Should not reach EOF during the load test");
        }
        // THEN – markSupported must still be true
        assertTrue(largeStream.markSupported(), "After many reads on a large stream, markSupported() must still return true");
    }

    @Test
    void repeatedMarkSupportedCallsAlwaysReturnTrue() {
        // GIVEN – a fresh stream
        for (int i = 0; i < 5; i++) {
            // WHEN
            boolean supported = stream.markSupported();
            // THEN
            assertTrue(supported, "Repeated call #" + (i + 1) + " to markSupported() must return true");
        }
    }
}
package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StreamGobbler_run_Test {

    /**
     * Mocked static helper for {@link IOUtilities}.
     */
    private static MockedStatic<IOUtilities> ioUtilitiesMock;

    private static class NormalCase {

        final InputStream stream;

        final String expected;

        final String description;

        NormalCase(InputStream stream, String expected, String description) {
            this.stream = stream;
            this.expected = expected;
            this.description = description;
        }
    }

    private static class CloseTrackingInputStream extends ByteArrayInputStream {

        boolean closed = false;

        CloseTrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Mock all static calls to IOUtilities so we can verify resource closing.
        ioUtilitiesMock = mockStatic(IOUtilities.class);
        // By default let IOUtilities.close delegate to the real close() method.
        ioUtilitiesMock.when(() -> IOUtilities.close(any(Closeable.class))).thenAnswer(invocation -> {
            AutoCloseable ac = invocation.getArgument(0);
            if (ac != null) {
                // may throw – let the caller see it.
                ac.close();
            }
            return null;
        });
    }

    @BeforeEach
    void setupBeforeEach() {
        ioUtilitiesMock.reset();
        // Re‑apply the default delegating behaviour after reset.
        ioUtilitiesMock.when(() -> IOUtilities.close(any(Closeable.class))).thenAnswer(invocation -> {
            AutoCloseable ac = invocation.getArgument(0);
            if (ac != null) {
                ac.close();
            }
            return null;
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static mock.
        ioUtilitiesMock.close();
    }

    private static Stream<NormalCase> normalCaseProvider() {
        String lineSep = System.getProperty("line.separator");
        // 1. Empty input stream
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        // no line separators
        String emptyExpected = "";
        NormalCase emptyCase = new NormalCase(empty, emptyExpected, "Empty input should produce an empty result string.");
        // 2. Single line without a terminating newline
        InputStream single = new ByteArrayInputStream("only line".getBytes());
        NormalCase singleCase = new NormalCase(single, "only line" + lineSep, "Single line without trailing newline should still have a line separator appended.");
        // 3. Mixed line separators
        InputStream mixed = new ByteArrayInputStream("line1\rline2\r\nline3\n".getBytes());
        String mixedExpected = "line1" + lineSep + "line2" + lineSep + "line3" + lineSep;
        NormalCase mixedCase = new NormalCase(mixed, mixedExpected, "BufferedReader treats \\r, \\r\\n and \\n uniformly as line terminators.");
        return Stream.of(emptyCase, singleCase, mixedCase);
    }

    /**
     * Verifies that {@link StreamGobbler#run()} reads the whole stream,
     * concatenates the lines with the platform line separator and stores the
     * result that can be retrieved via {@link StreamGobbler#getResult()}.
     */
    @Test
    void run_shouldReadAllLinesAndStoreResult() throws Exception {
        // GIVEN
        String input = "first line\nsecond line\r\nthird line";
        // BufferedReader.readLine() strips line‑terminators, so we expect each line
        // followed by the system line separator.
        String expected = "first line" + System.getProperty("line.separator") + "second line" + System.getProperty("line.separator") + "third line" + System.getProperty("line.separator");
        InputStream is = new ByteArrayInputStream(input.getBytes());
        StreamGobbler gobbler = new StreamGobbler(is);
        // WHEN
        gobbler.run();
        // THEN
        assertEquals(expected, gobbler.getResult(), "The result should contain all lines separated by the system line separator.");
        // Verify that both the InputStreamReader and BufferedReader are closed.
        ioUtilitiesMock.verify(() -> IOUtilities.close(any(InputStreamReader.class)));
        ioUtilitiesMock.verify(() -> IOUtilities.close(any(BufferedReader.class)));
    }

    /**
     * Verifies that when an {@link IOException} occurs while reading the stream,
     * the exception message is stored as the result and resources are still closed.
     */
    @Test
    void run_whenIOExceptionOccurs_shouldStoreExceptionMessage() throws Exception {
        // GIVEN
        final String message = "simulated read error";
        InputStream faultyStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException(message);
            }
        };
        StreamGobbler gobbler = new StreamGobbler(faultyStream);
        // WHEN
        gobbler.run();
        // THEN
        assertEquals(message, gobbler.getResult(), "When an IOException occurs, the result should be the exception message.");
        // In this failure path both the InputStreamReader and BufferedReader are still
        // passed to IOUtilities.close (they will be null). Verify that close is invoked
        // twice – the exact arguments are not important for this test.
        ioUtilitiesMock.verify(() -> IOUtilities.close(any(Closeable.class)));
        ioUtilitiesMock.verify(() -> IOUtilities.close(any(Closeable.class)));
    }

    @ParameterizedTest(name = "{index}: {0.description}")
    @MethodSource("normalCaseProvider")
    void run_normalScenarios_shouldProduceExpectedResult(NormalCase tc) throws Exception {
        // GIVEN
        StreamGobbler gobbler = new StreamGobbler(tc.stream);
        // WHEN
        gobbler.run();
        // THEN
        assertEquals(tc.expected, gobbler.getResult(), "Result does not match expected for case: " + tc.description);
        // Verify both resources are closed.
        ioUtilitiesMock.verify(() -> IOUtilities.close(any(InputStreamReader.class)));
        ioUtilitiesMock.verify(() -> IOUtilities.close(any(BufferedReader.class)));
    }

    @Test
    void run_nullInputStream_shouldPropagateNullPointerException() {
        // GIVEN
        StreamGobbler gobbler = new StreamGobbler(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, gobbler::run, "Passing a null InputStream should cause a NullPointerException from InputStreamReader.");
    }

    @Test
    void run_shouldCloseUnderlyingInputStream_viaIOUtilities() throws Exception {
        // GIVEN
        CloseTrackingInputStream tracking = new CloseTrackingInputStream("data".getBytes());
        StreamGobbler gobbler = new StreamGobbler(tracking);
        // WHEN
        gobbler.run();
        // THEN
        assertTrue(tracking.closed, "The underlying InputStream should have been closed by the close() call inside IOUtilities.");
    }

    @Test
    void run_whenSecurityManagerDeniesLineSeparator_shouldPropagateSecurityException() throws Exception {
        // Save the original SecurityManager so we can restore it after the test.
        SecurityManager original = System.getSecurityManager();
        // Custom SecurityManager that throws on attempts to read "line.separator".
        SecurityManager denyingSM = new SecurityManager() {

            @Override
            public void checkPermission(java.security.Permission perm) {
                // Allow everything else.
            }

            @Override
            public void checkPropertyAccess(String key) {
                if ("line.separator".equals(key)) {
                    throw new SecurityException("Access denied to line.separator");
                }
            }
        };
        try {
            System.setSecurityManager(denyingSM);
            InputStream is = new ByteArrayInputStream("test".getBytes());
            StreamGobbler gobbler = new StreamGobbler(is);
            // The SecurityException is unchecked and should propagate out of run().
            assertThrows(SecurityException.class, gobbler::run, "A SecurityException while accessing the line separator should propagate.");
        } finally {
            // Restore original SecurityManager to avoid side effects on other tests.
            System.setSecurityManager(original);
        }
    }

    @Test
    void run_whenCloseThrowsIOException_shouldPropagateIOException() throws Exception {
        // GIVEN
        InputStream is = new ByteArrayInputStream("hello".getBytes());
        StreamGobbler gobbler = new StreamGobbler(is);
        // Configure the static mock to throw when closing an InputStreamReader.
        ioUtilitiesMock.when(() -> IOUtilities.close(any(InputStreamReader.class))).thenThrow(new IOException("forced close error"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, gobbler::run, "IOException from closing InputStreamReader should propagate.");
        assertEquals("forced close error", ex.getMessage());
    }

    @Test
    void run_whenCloseBufferedReaderThrowsIOException_shouldPropagateIOException() throws Exception {
        // GIVEN
        InputStream is = new ByteArrayInputStream("hello".getBytes());
        StreamGobbler gobbler = new StreamGobbler(is);
        // Throw on BufferedReader close, let InputStreamReader close succeed.
        ioUtilitiesMock.when(() -> IOUtilities.close(any(BufferedReader.class))).thenThrow(new IOException("forced close error on BufferedReader"));
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, gobbler::run, "IOException from closing BufferedReader should propagate.");
        assertEquals("forced close error on BufferedReader", ex.getMessage());
    }
}

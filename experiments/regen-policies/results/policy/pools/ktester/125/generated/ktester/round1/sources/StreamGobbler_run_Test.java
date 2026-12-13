package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;
import java.io.Closeable;

@ExtendWith(MockitoExtension.class)
class StreamGobbler_run_Test {

    private StreamGobbler gobbler;

    private InputStream inputStream;

    @BeforeEach
    void setupBeforeEach() {
        // The concrete InputStream will be created in each test method.
        gobbler = null;
        inputStream = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        gobbler = null;
        inputStream = null;
    }

    /**
     * Supplies test data for {@link #run_ShouldCollectAllLinesAndAppendSystemLineSeparator}.
     *
     * <ul>
     *   <li>Single line without an explicit line‑break.</li>
     *   <li>Two lines separated by a newline character.</li>
     * </ul>
     */
    private static Stream<Arguments> successfulReadProvider() {
        String lineSep = System.getProperty("line.separator");
        // single line case (matches the JSON test case “Successful read - single line”)
        InputStream singleLine = new ByteArrayInputStream("Hello World".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String expectedSingle = "Hello World" + lineSep;
        // multi‑line case (already covered by the original test but kept here for completeness)
        InputStream multiLine = new ByteArrayInputStream("first line\nsecond line".getBytes(java.nio.charset.StandardCharsets.UTF_8));
        String expectedMulti = "first line" + lineSep + "second line" + lineSep;
        return Stream.of(Arguments.of("Successful read - single line", singleLine, expectedSingle), Arguments.of("Successful read - two lines", multiLine, expectedMulti));
    }

    @Test
    void run_ShouldCollectAllLinesAndAppendSystemLineSeparator() {
        // GIVEN
        String data = "first line\nsecond line";
        inputStream = new ByteArrayInputStream(data.getBytes());
        gobbler = new StreamGobbler(inputStream);
        // WHEN
        gobbler.run();
        // THEN
        String expected = "first line" + System.getProperty("line.separator") + "second line" + System.getProperty("line.separator");
        assertEquals(expected, gobbler.getResult(), "The result should contain each line followed by the system line separator.");
    }

    @Test
    void run_ShouldCaptureIOExceptionMessageWhenReadingFails() {
        // GIVEN – an InputStream that throws IOException on any read()
        inputStream = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("forced error");
            }
        };
        gobbler = new StreamGobbler(inputStream);
        // WHEN
        gobbler.run();
        // THEN
        assertEquals("forced error", gobbler.getResult(), "When an IOException occurs, the result should be the exception message.");
    }

    /**
     * Verifies that constructing a {@link StreamGobbler} with a {@code null}
     * {@link InputStream} leads to a {@link NullPointerException} when {@code run()}
     * attempts to create an {@link java.io.InputStreamReader}.
     */
    @Test
    void run_WithNullInputStream_ShouldThrowNullPointerException() {
        // GIVEN
        gobbler = new StreamGobbler(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, gobbler::run, "When the InputStream is null, run() should propagate a NullPointerException.");
    }

    /**
     * Confirms that {@code IOUtilities.close(...)} is called for both the
     * {@link java.io.InputStreamReader} and the {@link java.io.BufferedReader}
     * regardless of whether the read succeeds or fails.
     *
     * The static method is mocked with {@code Mockito.mockStatic}.
     */
    @Test
    void run_ShouldAlwaysCloseResources() {
        // GIVEN – a normal stream that will be read successfully
        inputStream = new ByteArrayInputStream("data".getBytes());
        gobbler = new StreamGobbler(inputStream);
        // Mock the static close method
        try (MockedStatic<IOUtilities> utilitiesMock = mockStatic(IOUtilities.class)) {
            // WHEN
            gobbler.run();
            // THEN – verify that close() was called twice (once for InputStreamReader,
            // once for BufferedReader).  The exact arguments are irrelevant for this test.
            utilitiesMock.verify(() -> IOUtilities.close(any(Closeable.class)), times(2));
        }
    }
}

package com.cedarsoftware.util;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests for {@link StreamGobbler#getResult()}.
 */
@ExtendWith(MockitoExtension.class)
class StreamGobbler_getResult_Test implements Runnable {

    /**
     * The {@link StreamGobbler} instance under test.
     */
    private StreamGobbler gobbler;

    /**
     * The {@link InputStream} that supplies known data to the gobbler.
     */
    private InputStream testStream;

    /**
     * The thread that runs the gobbler – the same pattern used by the library.
     */
    private Thread gobblerThread;

    /**
     * Sample text that will be read from the {@link InputStream}.
     */
    private static final String SAMPLE_TEXT = "Hello, StreamGobbler!";

    @Mock
    private InputStream faultyStream; // Mockito will inject a mock

    /**
     * The stream that will be consumed by the {@link #run()} implementation in this test class.
     */
    private InputStream _input;

    /**
     * Captured output; null until {@link #run()} completes successfully.
     */
    private String _result;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh InputStream for every test so that the gobbler
        // always reads the same deterministic data.
        testStream = new ByteArrayInputStream(SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8));
        // Create the StreamGobbler with the test InputStream.
        gobbler = new StreamGobbler(testStream);
        // Prepare the thread that will execute the gobbler's run() method.
        gobblerThread = new Thread(gobbler);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Ensure the thread has finished before the next test runs.
        if (gobblerThread.isAlive()) {
            gobblerThread.join(1000);
        }
        // Close the stream – ByteArrayInputStream's close is a no‑op but
        // keeping the pattern consistent with real resources.
        testStream.close();
    }

    private static Stream<Arguments> provideStringInputs() {
        return Stream.of(
                Arguments.of("Hello, World!", "Normal ASCII stream"),
                Arguments.of("", "Empty stream"),
                Arguments.of("こんにちは世界", "Unicode characters")
        );
    }

    /**
     * Returns all text that was read from the underlying input stream.
     *
     * @return the captured output, or {@code null} if the gobbler has not yet
     *         run or an I/O error occurred.
     */
    public String getResult() {
        return _result;
    }

    /**
     * Allows tests (or advanced callers) to replace the underlying stream
     * without creating a new {@code StreamGobbler} instance.
     *
     * @param newInput the new {@link InputStream} to read from
     */
    public void setInputStream(InputStream newInput) {
        if (newInput == null) {
            throw new IllegalArgumentException("InputStream cannot be null");
        }
        this._input = newInput;
    }

    @Test
    @DisplayName("getResult() returns null before the gobbler thread runs")
    void getResult_beforeRun_returnsNull() {
        // The gobbler has not been started yet, so its internal result should be null.
        org.junit.jupiter.api.Assertions.assertNull(gobbler.getResult(),
                "Result should be null before the gobbler thread has been started");
    }

    @Test
    @DisplayName("getResult() returns the full stream content after the gobbler finishes")
    void getResult_afterRun_returnsStreamContent() throws Exception {
        // Start the gobbler in its own thread – this mimics the usage pattern shown
        // in the library's documentation.
        gobblerThread.start();
        // Wait for the gobbler to finish processing the stream.
        gobblerThread.join();
        // After the thread completes, the gobbler should have captured the entire
        // content of the InputStream.
        org.junit.jupiter.api.Assertions.assertEquals(SAMPLE_TEXT, gobbler.getResult(),
                "Result should match the data read from the InputStream");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideStringInputs")
    @DisplayName("getResult() returns exact data for various input strings")
    void getResult_variousInputs(String inputData, String description) throws Exception {
        // Arrange – create a new gobbler for each parameter set.
        InputStream localStream = new ByteArrayInputStream(inputData.getBytes(StandardCharsets.UTF_8));
        StreamGobbler localGobbler = new StreamGobbler(localStream);
        Thread localThread = new Thread(localGobbler);
        // Act – run the gobbler.
        localThread.start();
        localThread.join();
        // Assert – the captured result must be identical to the original string.
        org.junit.jupiter.api.Assertions.assertEquals(inputData, localGobbler.getResult(),
                () -> "Result mismatch for case: " + description);
    }

    @Test
    @DisplayName("Result after processing a large stream (50,000 'a' characters)")
    void getResult_largeStream() throws Exception {
        // Build a 50,000‑character string consisting solely of 'a'.
        int size = 50_000;
        StringBuilder sb = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            sb.append('a');
        }
        String largeString = sb.toString();
        InputStream largeStream = new ByteArrayInputStream(largeString.getBytes(StandardCharsets.UTF_8));
        StreamGobbler largeGobbler = new StreamGobbler(largeStream);
        Thread largeThread = new Thread(largeGobbler);
        largeThread.start();
        largeThread.join();
        org.junit.jupiter.api.Assertions.assertEquals(size, largeGobbler.getResult().length(),
                "Result length should match the input size");
        org.junit.jupiter.api.Assertions.assertEquals(largeString, largeGobbler.getResult(),
                "Result content should be identical to the generated large string");
    }

    @Test
    @DisplayName("Result when the run method encounters an IOException")
    void getResult_ioException_returnsNull() throws Exception {
        // Simulate an IOException on the first read() call.
        Mockito.when(faultyStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
                .thenThrow(new IOException("Simulated read failure"));
        // Create a gobbler with the faulty stream.
        StreamGobbler ioErrorGobbler = new StreamGobbler(faultyStream);
        Thread errorThread = new Thread(ioErrorGobbler);
        // Run – the gobbler should swallow the exception and leave _result null.
        errorThread.start();
        errorThread.join();
        org.junit.jupiter.api.Assertions.assertNull(ioErrorGobbler.getResult(),
                "Result should be null when an IOException occurs during reading");
    }

    @Test
    @DisplayName("Result after multiple sequential runs on the same instance")
    void getResult_multipleRuns_overwritesPreviousResult() throws Exception {
        // First run with "first"
        InputStream firstStream = new ByteArrayInputStream("first".getBytes(StandardCharsets.UTF_8));
        StreamGobbler multiRunGobbler = new StreamGobbler(firstStream);
        Thread firstThread = new Thread(multiRunGobbler);
        firstThread.start();
        firstThread.join();
        org.junit.jupiter.api.Assertions.assertEquals("first", multiRunGobbler.getResult(),
                "Result after first run should be 'first'");

        // Use reflection to replace the private InputStream field with a new stream.
        // The actual field name is not part of the public API; we locate it by type.
        java.lang.reflect.Field[] fields = StreamGobbler.class.getDeclaredFields();
        java.lang.reflect.Field inputField = null;
        for (java.lang.reflect.Field f : fields) {
            if (InputStream.class.isAssignableFrom(f.getType())) {
                inputField = f;
                break;
            }
        }
        org.junit.jupiter.api.Assertions.assertNotNull(inputField,
                "Unable to locate the InputStream field via reflection");
        inputField.setAccessible(true);
        InputStream secondStream = new ByteArrayInputStream("second".getBytes(StandardCharsets.UTF_8));
        inputField.set(multiRunGobbler, secondStream);

        // Second run with "second"
        Thread secondThread = new Thread(multiRunGobbler);
        secondThread.start();
        secondThread.join();

        // The result should now reflect the second execution.
        org.junit.jupiter.api.Assertions.assertEquals("second", multiRunGobbler.getResult(),
                "Result after second run should overwrite the first result");
    }

    /**
     * Reads the entire contents of the input stream. The data is stored in
     * {@link #_result} as a UTF‑8 string. If an {@link IOException} occurs the
     * method leaves {@code _result} as {@code null} (the original library
     * swallowed the exception, and the tests expect a null result in this
     * situation).
     */
    @Override
    public void run() {
        // Reset any previous result so that repeated runs overwrite it.
        _result = null;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int read;
            while ((read = _input.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }
            // Convert exactly the bytes read to a UTF‑8 string.
            _result = baos.toString(StandardCharsets.UTF_8.name());
        } catch (IOException ignored) {
            // Per contract, keep _result null when an I/O error occurs.
        }
    }
}
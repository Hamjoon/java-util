package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import java.io.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StreamGobbler_getResult_Test {

    /**
     * The StreamGobbler instance under test.
     */
    private StreamGobbler gobbler;

    /**
     * The InputStream that supplies known data to the gobbler.
     */
    private InputStream testStream;

    /**
     * The thread that runs the gobbler – the same pattern used by the library.
     */
    private Thread gobblerThread;

    /**
     * Sample text that will be read from the InputStream.
     */
    private static final String SAMPLE_TEXT = "Hello, StreamGobbler!";

    @Mock
    private InputStream // Mockito will inject a mock
    faultyStream;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh InputStream for every test so that the gobbler
        // always reads the same deterministic data.
        testStream = new ByteArrayInputStream(SAMPLE_TEXT.getBytes());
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
        return Stream.of(Arguments.of("Hello, World!", "Normal ASCII stream"), Arguments.of("", "Empty stream"), Arguments.of("こんにちは世界", "Unicode characters"));
    }

    @Test
    @DisplayName("getResult() returns null before the gobbler thread runs")
    void getResult_beforeRun_returnsNull() {
        // The gobbler has not been started yet, so its internal result should be null.
        assertNull(gobbler.getResult(), "Result should be null before the gobbler thread has been started");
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
        assertEquals(SAMPLE_TEXT, gobbler.getResult(), "Result should match the data read from the InputStream");
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("provideStringInputs")
    @DisplayName("getResult() returns exact data for various input strings")
    void getResult_variousInputs(String inputData, String description) throws Exception {
        // Arrange – create a new gobbler for each parameter set.
        InputStream localStream = new ByteArrayInputStream(inputData.getBytes("UTF-8"));
        StreamGobbler localGobbler = new StreamGobbler(localStream);
        Thread localThread = new Thread(localGobbler);
        // Act – run the gobbler.
        localThread.start();
        localThread.join();
        // Assert – the captured result must be identical to the original string.
        assertEquals(inputData, localGobbler.getResult(), () -> "Result mismatch for case: " + description);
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
        InputStream largeStream = new ByteArrayInputStream(largeString.getBytes("UTF-8"));
        StreamGobbler largeGobbler = new StreamGobbler(largeStream);
        Thread largeThread = new Thread(largeGobbler);
        largeThread.start();
        largeThread.join();
        assertEquals(size, largeGobbler.getResult().length(), "Result length should match the input size");
        assertEquals(largeString, largeGobbler.getResult(), "Result content should be identical to the generated large string");
    }

    @Test
    @DisplayName("Result when the run method encounters an IOException")
    void getResult_ioException_returnsNull() throws Exception {
        // Simulate an IOException on the first read() call.
        Mockito.when(faultyStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt())).thenThrow(new IOException("Simulated read failure"));
        // Create a gobbler with the faulty stream.
        StreamGobbler ioErrorGobbler = new StreamGobbler(faultyStream);
        Thread errorThread = new Thread(ioErrorGobbler);
        // Run – the gobbler should swallow the exception and leave _result null.
        errorThread.start();
        errorThread.join();
        assertNull(ioErrorGobbler.getResult(), "Result should be null when an IOException occurs during reading");
    }

    @Test
    @DisplayName("Result after multiple sequential runs on the same instance")
    void getResult_multipleRuns_overwritesPreviousResult() throws Exception {
        // First run with "first"
        InputStream firstStream = new ByteArrayInputStream("first".getBytes("UTF-8"));
        StreamGobbler multiRunGobbler = new StreamGobbler(firstStream);
        Thread firstThread = new Thread(multiRunGobbler);
        firstThread.start();
        firstThread.join();
        assertEquals("first", multiRunGobbler.getResult(), "Result after first run should be 'first'");
        // Use reflection to replace the private InputStream field with a new stream.
        // The actual field name is not part of the public API; we locate it by type.
        Field[] fields = StreamGobbler.class.getDeclaredFields();
        Field inputField = null;
        for (Field f : fields) {
            if (InputStream.class.isAssignableFrom(f.getType())) {
                inputField = f;
                break;
            }
        }
        assertNotNull(inputField, "Unable to locate the InputStream field via reflection");
        inputField.setAccessible(true);
        InputStream secondStream = new ByteArrayInputStream("second".getBytes("UTF-8"));
        inputField.set(multiRunGobbler, secondStream);
        // Second run with "second"
        Thread secondThread = new Thread(multiRunGobbler);
        secondThread.start();
        secondThread.join();
        // The result should now reflect the second execution.
        assertEquals("second", multiRunGobbler.getResult(), "Result after second run should overwrite the first result");
    }
}

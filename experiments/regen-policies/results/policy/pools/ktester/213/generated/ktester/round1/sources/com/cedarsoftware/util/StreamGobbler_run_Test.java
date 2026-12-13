package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class StreamGobbler_run_Test {

    /**
     * Mocked static wrapper for {@link IOUtilities} so that the close calls do not interfere with the test.
     */
    private static MockedStatic<IOUtilities> ioUtilitiesMock;

    @BeforeAll
    static void setupBeforeAll() {
        // Mock the static close methods – they simply swallow any exception.
        ioUtilitiesMock = org.mockito.Mockito.mockStatic(IOUtilities.class);
        // Disambiguate the overloaded close() method by specifying the Closeable type.
        ioUtilitiesMock.when(() -> IOUtilities.close(org.mockito.ArgumentMatchers.<Closeable>any())).thenAnswer(invocation -> null);
    }

    @AfterAll
    static void teardownAfterAll() {
        if (ioUtilitiesMock != null) {
            ioUtilitiesMock.close();
        }
    }

    /**
     * Supplies the arguments for {@link #testRunNormalOperation}.
     *
     * @return a stream of arguments: description, input text, expected result
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> provideNormalOperationCases() {
        // Case 1: three lines – ensures the loop iterates more than once.
        String threeLines = String.join(System.lineSeparator(), "Line1", "Line2", "Line3");
        String threeLinesExpected = threeLines + System.lineSeparator();
        // Case 2: empty InputStream – should yield an empty string (no line separator).
        String empty = "";
        String emptyExpected = "";
        return Stream.of(arguments("Multiple lines (3)", threeLines, threeLinesExpected), arguments("Empty InputStream", empty, emptyExpected));
    }

    /**
     * Verify that {@code run()} reads all lines from the supplied InputStream,
     * concatenates them with the platform line separator and stores the result.
     */
    @Test
    void testRunReadsAllLines() throws IOException {
        // GIVEN: an InputStream containing two lines
        String inputText = "first line" + System.lineSeparator() + "second line";
        InputStream input = new ByteArrayInputStream(inputText.getBytes());
        // AND: a StreamGobbler instance wrapping that InputStream
        StreamGobbler gobbler = new StreamGobbler(input);
        // WHEN: the runnable is executed
        gobbler.run();
        // THEN: the result should contain each line followed by a line separator
        String expected = "first line" + System.lineSeparator() + "second line" + System.lineSeparator();
        assertEquals(expected, gobbler.getResult(), "The gobbler should return the concatenated lines with line separators");
    }

    /**
     * Verify that {@code run()} captures an {@link IOException} thrown while reading
     * and stores the exception message as the result.
     */
    @Test
    void testRunHandlesIOException() {
        // GIVEN: an InputStream that throws IOException on any read attempt
        InputStream failingInput = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("simulated read failure");
            }
        };
        // AND: a StreamGobbler instance wrapping that InputStream
        StreamGobbler gobbler = new StreamGobbler(failingInput);
        // WHEN: the runnable is executed
        gobbler.run();
        // THEN: the result should be the exception message
        assertEquals("simulated read failure", gobbler.getResult(), "The gobbler should store the IOException message when reading fails");
    }

    /**
     * Parameterized test covering normal operation scenarios:
     * <ul>
     *   <li>Multiple lines – verifies proper concatenation with line separators.</li>
     *   <li>Empty stream – expects an empty string (no trailing separator).</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideNormalOperationCases")
    void testRunNormalOperation(String description, String inputText, String expectedResult) {
        // GIVEN: an InputStream built from the supplied text (may be empty)
        InputStream input = new ByteArrayInputStream(inputText.getBytes());
        // AND: a StreamGobbler instance wrapping that InputStream
        StreamGobbler gobbler = new StreamGobbler(input);
        // WHEN: the runnable is executed
        gobbler.run();
        // THEN: the stored result must match the expectation
        assertEquals(expectedResult, gobbler.getResult(), () -> "Failed case: " + description);
    }

    /**
     * Simulates a failure that occurs inside {@link BufferedReader#readLine()}.
     *
     * <p>We achieve this by providing an {@link InputStream} whose {@code read()}
     * method throws an {@link IOException}. The {@code BufferedReader} will
     * propagate this exception, exercising the catch block in {@code run()}.</p>
     */
    @Test
    void testRunBufferedReaderReadLineThrowsIOException() {
        // GIVEN: an InputStream that throws IOException on the first read()
        InputStream faultyInput = new InputStream() {

            private boolean firstCall = true;

            @Override
            public int read() throws IOException {
                if (firstCall) {
                    firstCall = false;
                    throw new IOException("BufferedReader readLine failure");
                }
                // After the exception, return -1 to indicate EOF (won't be reached)
                return -1;
            }
        };
        // AND: a StreamGobbler wrapping this InputStream
        StreamGobbler gobbler = new StreamGobbler(faultyInput);
        // WHEN: the runnable is executed
        gobbler.run();
        // THEN: the result should be the exception message from the read failure
        assertEquals("BufferedReader readLine failure", gobbler.getResult(), "The gobbler should capture the IOException message from BufferedReader.readLine()");
    }
}

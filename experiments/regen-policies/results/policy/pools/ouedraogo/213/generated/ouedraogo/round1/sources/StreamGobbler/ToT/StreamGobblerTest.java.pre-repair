package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;

/**
 * JUnit‑4 test suite for {@link StreamGobbler}.
 *
 * <p>The suite was devised by three “experts”, each contributing a
 * distinct test case that together cover the typical, edge‑case and
 * error‑scenario behaviours of the class.</p>
 *
 * <ul>
 *   <li>Expert 1 – verifies the default state of {@code getResult()}
 *       before {@code run()} is invoked.</li>
 *   <li>Expert 2 – checks that {@code run()} correctly captures multiple
 *       lines and respects the platform line‑separator.</li>
 *   <li>Expert 3 – forces an {@link IOException} from the supplied
 *       {@link InputStream} and ensures the exception message is stored
 *       as the result.</li>
 * </ul>
 *
 * All tests use only the public API of {@code StreamGobbler} and core
 * JDK classes; no mocking frameworks are employed.
 */
public class StreamGobblerTest {

    /**
     * Expert 1 – Default state test.
     *
     * <p>Before {@code run()} has been called the internal result field
     * should be {@code null}. This confirms that {@code getResult()} does
     * not perform lazy initialization.</p>
     */
    @Test
    public void expert1_getResultBeforeRun_isNull() {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);

        assertThat("Result should be null before run()", gobbler.getResult(), is(nullValue()));
    }

    /**
     * Expert 2 – Normal operation test.
     *
     * <p>Provides a stream containing several lines separated by '\n'.
     * The {@code run()} method must read each line, append the platform
     * line separator, and store the concatenated string.</p>
     */
    @Test
    public void expert2_runCollectsLinesWithSystemSeparator() {
        String input = "first line\nsecond line\nthird line";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        StreamGobbler gobbler = new StreamGobbler(in);

        gobbler.run();

        String expectedSeparator = System.getProperty("line.separator");
        String expected = "first line" + expectedSeparator +
                          "second line" + expectedSeparator +
                          "third line" + expectedSeparator;

        assertThat("Result should contain all lines with system separator",
                   gobbler.getResult(), is(equalTo(expected)));
    }

    /**
     * Expert 2 – Empty stream edge case.
     *
     * <p>An empty stream should result in an empty string (not {@code null})
     * after execution.</p>
     */
    @Test
    public void expert2_runWithEmptyStream_returnsEmptyString() {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);

        gobbler.run();

        assertThat("Result for empty stream should be empty string",
                   gobbler.getResult(), is(equalTo("")));
    }

    /**
     * Expert 3 – IOException handling test.
     *
     * <p>Uses a custom {@link InputStream} that throws an {@link IOException}
     * when any read operation is attempted. The {@code run()} method should
     * catch the exception and store its message as the result.</p>
     */
    @Test
    public void expert3_runWhenIOException_setsResultToExceptionMessage() {
        final String errorMessage = "Simulated read failure";

        InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException(errorMessage);
            }
        };

        StreamGobbler gobbler = new StreamGobbler(failingStream);
        gobbler.run();

        assertThat("Result should contain the IOException message",
                   gobbler.getResult(), is(equalTo(errorMessage)));
    }
}

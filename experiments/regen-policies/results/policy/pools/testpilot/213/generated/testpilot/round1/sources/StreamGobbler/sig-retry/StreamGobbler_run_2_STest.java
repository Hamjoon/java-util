package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.Field;

/**
 * Tests the {@link StreamGobbler#run()} method.
 *
 * The test verifies that:
 * <ul>
 *   <li>The data from the supplied {@link InputStream} is written to the supplied {@link OutputStream}
 *       (when the output stream is not {@code null}).</li>
 *   <li>The same data is captured internally by the gobbler and can be retrieved via the private
 *       {@code result} (or {@code sb}) field.</li>
 *   <li>The gobbler also works when the output stream is {@code null} – it still captures the data.</li>
 * </ul>
 */
public class StreamGobbler_run_2_STest {

    @Test
    public void testRun() throws Exception {
        // ----- Arrange -------------------------------------------------------
        String payload = "First line\nSecond line\nThird line";
        InputStream in = new ByteArrayInputStream(payload.getBytes("UTF-8"));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // The current StreamGobbler version only provides a single‑argument constructor.
        // We therefore create the instance with the InputStream and inject the OutputStream
        // via reflection (the private field is named "out" in the library implementation).
        StreamGobbler gobblerWithOut = new StreamGobbler(in);
        injectOutputStream(gobblerWithOut, out);

        // ----- Act -----------------------------------------------------------
        gobblerWithOut.run();

        // ----- Assert ---------------------------------------------------------
        // 1. The output stream received exactly the same bytes
        assertEquals("Output stream should contain the same data as the input",
                     payload, out.toString("UTF-8"));

        // 2. The internal captured result matches the payload
        String captured = getCapturedResult(gobblerWithOut);
        assertEquals("Internal captured result must equal the payload", payload, captured);

        // ----- Now test the null‑output‑stream case -------------------------
        InputStream in2 = new ByteArrayInputStream(payload.getBytes("UTF-8"));
        StreamGobbler gobblerNoOut = new StreamGobbler(in2); // no output stream injected
        gobblerNoOut.run();

        // The internal result must still be correct even when no output stream is supplied
        String capturedNoOut = getCapturedResult(gobblerNoOut);
        assertEquals("Captured result must be correct when output stream is null",
                     payload, capturedNoOut);
    }

    /**
     * Helper that injects an {@link OutputStream} into a {@link StreamGobbler}
     * instance via reflection.  The field name used by the library is {@code out}.
     *
     * @param gobbler the gobbler instance
     * @param out the output stream to inject (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void injectOutputStream(StreamGobbler gobbler, OutputStream out) throws Exception {
        Field outField = StreamGobbler.class.getDeclaredField("out");
        outField.setAccessible(true);
        outField.set(gobbler, out);
    }

    /**
     * Retrieves the internal {@link StringBuilder} (or {@link String}) that the {@link StreamGobbler}
     * uses to store the gobbled data.  The implementation historically used a private field
     * named either {@code result} or {@code sb}.
     *
     * @param gobbler the instance under test
     * @return the captured data as a {@link String}
     * @throws Exception if reflection fails
     */
    private static String getCapturedResult(StreamGobbler gobbler) throws Exception {
        // Try the most common field names; if none exist, the test will fail loudly.
        String[] possibleNames = {"result", "sb", "buffer"};
        for (String name : possibleNames) {
            try {
                Field f = StreamGobbler.class.getDeclaredField(name);
                f.setAccessible(true);
                Object value = f.get(gobbler);
                if (value instanceof StringBuilder) {
                    return ((StringBuilder) value).toString();
                } else if (value instanceof CharSequence) {
                    return value.toString();
                } else if (value instanceof String) {
                    return (String) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            }
        }
        fail("Unable to locate the internal result field in StreamGobbler via reflection.");
        return null; // unreachable
    }
}

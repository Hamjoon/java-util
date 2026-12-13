package com.cedarsoftware.util;

import org.junit.Test;

import java.io.StringReader;
import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests the {@link FastReader#getLastSnippet()} method.
 * The test reads a token from the FastReader (using whatever public
 * token‑reading method the class provides) and verifies that the snippet
 * returned matches the token that was read.
 */
public class FastReader_getLastSnippet_8_SBTest {

    @Test
    public void testGetLastSnippet() throws Exception {
        // Arrange: create a FastReader over a known input string.
        // The FastReader constructor requires a Reader, a buffer size and a push‑back size.
        FastReader reader = new FastReader(new StringReader("hello world"), 1024, 0);

        // Act: read the first token using the public token‑reading method.
        // FastReader may expose the token method under different names (e.g. next(), read(),
        // readToken(), etc.).  We locate the first such method via reflection.
        Method tokenMethod;
        try {
            tokenMethod = FastReader.class.getMethod("next");          // Scanner‑like API
        } catch (NoSuchMethodException e1) {
            try {
                tokenMethod = FastReader.class.getMethod("read");      // Simple read‑token API
            } catch (NoSuchMethodException e2) {
                try {
                    tokenMethod = FastReader.class.getMethod("readToken"); // Alternative name
                } catch (NoSuchMethodException e3) {
                    throw new IllegalStateException(
                        "FastReader does not expose a public token‑reading method", e3);
                }
            }
        }

        // The token‑reading method is expected to return a String.
        String token = (String) tokenMethod.invoke(reader);

        // Retrieve the snippet that FastReader stored for the last token.
        String snippet = reader.getLastSnippet();

        // Assert: the snippet must be identical to the token that was read.
        assertEquals(
                "The snippet returned by getLastSnippet() should match the token read",
                token,
                snippet);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Convention#throwIfNull(Object, String)}.
 *
 * The {@code Convention.throwIfNull} method is expected to:
 * <ul>
 *   <li>Do nothing (i.e., not throw) when the supplied value is non‑null, regardless of the message
 *       (including {@code null} or empty strings).</li>
 *   <li>Throw an {@link IllegalArgumentException} when the supplied value is {@code null},
 *       using the supplied message (which may be {@code null} or empty).</li>
 * </ul>
 */
public class Convention_throwIfNull_1_SDTest {

    @Test
    public void testThrowIfNull() {
        // 1. Non‑null value with a valid message – should NOT throw.
        Convention.throwIfNull(new Object(), "valid message");

        // 2. Null value with a valid message – should throw IllegalArgumentException with that message.
        try {
            Convention.throwIfNull(null, "null value message");
            fail("Expected IllegalArgumentException when value is null");
        } catch (IllegalArgumentException e) {
            assertEquals("null value message", e.getMessage());
        }

        // 3. Non‑null value with a null message – should NOT throw.
        //    The method is only required to validate the *value*, not the message.
        Convention.throwIfNull(new Object(), null);

        // 4. Non‑null value with an empty message – should NOT throw.
        Convention.throwIfNull(new Object(), "");
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Convention;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Convention#throwIfNull(Object, String)}.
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

        // 3. Non‑null value with a null message – should throw IllegalArgumentException.
        try {
            Convention.throwIfNull(new Object(), null);
            fail("Expected IllegalArgumentException when message is null");
        } catch (IllegalArgumentException e) {
            // The implementation may use the null message directly or replace it; accept either.
            assertThat(e.getMessage(),
                    Matchers.anyOf(Matchers.nullValue(String.class), Matchers.equalTo("null")));
        }

        // 4. Non‑null value with an empty message – should throw IllegalArgumentException.
        try {
            Convention.throwIfNull(new Object(), "");
            fail("Expected IllegalArgumentException when message is empty");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.anyOf(Matchers.nullValue(String.class), Matchers.equalTo("")));
        }
    }
}

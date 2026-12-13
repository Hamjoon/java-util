package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.format.DateTimeFormatter;

/**
 * Tests for {@link TimestampConversions#toString(Object, Converter)}.
 */
public class TimestampConversions_toString_14_STest {

    @Test
    public void testToString_WithNonNullTimestamp() {
        // Arrange – create a concrete Timestamp
        Timestamp ts = new Timestamp(System.currentTimeMillis());

        // Act – invoke the method under test (the Converter argument is ignored by the implementation)
        String result = TimestampConversions.toString(ts, null);

        // Build the expected ISO‑8601 string (the implementation formats using UTC and ISO_INSTANT)
        Instant instant = ts.toInstant();
        String expected = DateTimeFormatter.ISO_INSTANT.format(instant);

        // Assert – the result should match the expected ISO‑8601 representation
        assertThat(result, is(expected));
    }

    @Test
    public void testToString_WithNullSource() {
        // Act – invoke the method under test with a null source
        String result = TimestampConversions.toString(null, null);

        // Assert – the result should be null
        assertThat(result, nullValue());
    }
}

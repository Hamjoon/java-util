package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.TimestampConversions;
import java.time.Duration;
import java.sql.Timestamp;
import java.util.Date;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Unit tests for {@link TimestampConversions#toDuration(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} value, but the
 * {@code toDuration} implementation only supports {@code Timestamp},
 * {@code Date}, {@code Number} and {@code Duration} source types. Passing a
 * {@code String} caused a {@code ClassCastException}. This revised test
 * exercises the supported source types and verifies that an
 * {@code IllegalArgumentException} is thrown for unsupported types.
 */
public class TimestampConversions_toDuration_5_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (the implementation under test does not rely on it for the cases below)
        Converter converter = Mockito.mock(Converter.class);

        // Act & Assert – conversion from a java.sql.Timestamp (interpreted as milliseconds since epoch)
        Timestamp ts = new Timestamp(12_345L);
        Duration fromTimestamp = TimestampConversions.toDuration(ts, converter);
        assertEquals(Duration.ofMillis(12_345L), fromTimestamp);

        // Act & Assert – conversion from a java.util.Date (interpreted as milliseconds since epoch)
        Date date = new Date(67_890L);
        Duration fromDate = TimestampConversions.toDuration(date, converter);
        assertEquals(Duration.ofMillis(67_890L), fromDate);

        // Act & Assert – conversion from a numeric value interpreted as milliseconds
        Duration fromNumber = TimestampConversions.toDuration(12345L, converter);
        assertEquals(Duration.ofMillis(12_345L), fromNumber);

        // Act & Assert – passing an already‑a Duration should return an equal Duration
        Duration original = Duration.ofSeconds(30);
        Duration fromDuration = TimestampConversions.toDuration(original, converter);
        assertEquals(original, fromDuration);

        // Act & Assert – unsupported source type should raise IllegalArgumentException
        try {
            TimestampConversions.toDuration(new Object(), converter);
            fail("Expected IllegalArgumentException for unsupported source type");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions conversion failure
            assertThat(e.getMessage(), Matchers.containsString("cannot convert"));
        }
    }
}

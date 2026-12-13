package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toTimestamp(Object, Converter)}.
 * The test covers several source types (Duration, Long, Timestamp, String) and verifies that
 * the method either performs the conversion itself or delegates to the supplied {@link Converter}.
 */
public class DurationConversions_toTimestamp_7_STest {

    @Test
    public void testToTimestamp() {
        // 1. Convert java.time.Duration → java.sql.Timestamp (no Converter needed)
        Duration duration = Duration.ofMillis(123_456_789L);
        Timestamp tsFromDuration = DurationConversions.toTimestamp(duration, null);
        assertNotNull("Timestamp from Duration should not be null", tsFromDuration);
        assertEquals("Timestamp time should match Duration millis", duration.toMillis(), tsFromDuration.getTime());

        // 2. Convert Long (epoch millis) → java.sql.Timestamp (no Converter needed)
        Long epochMillis = 987_654_321L;
        Timestamp tsFromLong = DurationConversions.toTimestamp(epochMillis, null);
        assertNotNull("Timestamp from Long should not be null", tsFromLong);
        assertEquals("Timestamp time should match Long value", epochMillis.longValue(), tsFromLong.getTime());

        // 3. Pass an existing Timestamp – the same instance should be returned
        Timestamp original = new Timestamp(5_555_555L);
        Timestamp tsFromTimestamp = DurationConversions.toTimestamp(original, null);
        assertSame("When a Timestamp is supplied, the same instance must be returned", original, tsFromTimestamp);

        // 4. Convert a String via a mocked Converter – the method must delegate to the Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringValue = "anyStringValue";
        Timestamp expectedFromString = new Timestamp(1_609_502_096_000L); // arbitrary value
        // Configure the mock to return the expected Timestamp when asked to convert the String
        Mockito.when(mockConverter.convert(Mockito.eq(stringValue), Mockito.eq(Timestamp.class)))
               .thenReturn(expectedFromString);

        Timestamp tsFromString = DurationConversions.toTimestamp(stringValue, mockConverter);
        assertSame("Conversion of String should be delegated to the provided Converter",
                   expectedFromString, tsFromString);

        // Verify that the mock was invoked exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(stringValue), Mockito.eq(Timestamp.class));
    }
}

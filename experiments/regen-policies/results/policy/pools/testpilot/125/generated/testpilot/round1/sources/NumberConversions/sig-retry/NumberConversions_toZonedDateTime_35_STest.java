package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 */
public class NumberConversions_toZonedDateTime_35_STest {

    @Test
    public void testToZonedDateTime_FromLongEpochMillis() {
        // Arrange – a Long that represents a known instant (epoch milliseconds)
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Long source = Long.valueOf(epochMillis);
        ZonedDateTime expected = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());

        // A mock Converter – not used by the implementation for these inputs but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Long epoch millis
        ZonedDateTime actual = NumberConversions.toZonedDateTime(source, mockConverter);

        // Assert – the instant and zone must match the expected value
        assertThat(actual, Matchers.equalTo(expected));
    }

    @Test
    public void testToZonedDateTime_FromZonedDateTime() {
        // Arrange – a source that is already a ZonedDateTime
        ZonedDateTime sourceZdt = ZonedDateTime.now();
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the ZonedDateTime
        ZonedDateTime actual = NumberConversions.toZonedDateTime(sourceZdt, mockConverter);

        // The conversion should return an equal ZonedDateTime (implementation may return the same instance)
        assertThat(actual, Matchers.equalTo(sourceZdt));
    }
}

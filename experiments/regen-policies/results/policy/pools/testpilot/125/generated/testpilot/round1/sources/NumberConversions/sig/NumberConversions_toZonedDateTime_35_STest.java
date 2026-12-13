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
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toZonedDateTime(Object, Converter)}.
 */
public class NumberConversions_toZonedDateTime_35_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a java.util.Date that represents a known instant
        long epochMillis = 1622548800000L; // 2021‑06‑01T12:00:00Z
        Date date = new Date(epochMillis);
        ZonedDateTime expectedFromDate = ZonedDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());

        // A mock Converter – not used by the implementation for these inputs but required by the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert the Date
        ZonedDateTime actualFromDate = NumberConversions.toZonedDateTime(date, mockConverter);

        // Assert – the instant and zone must match the expected value
        assertThat(actualFromDate, Matchers.equalTo(expectedFromDate));

        // -----------------------------------------------------------------
        // Additional scenario – the source object is already a ZonedDateTime
        ZonedDateTime sourceZdt = ZonedDateTime.now();
        ZonedDateTime actualFromZdt = NumberConversions.toZonedDateTime(sourceZdt, mockConverter);

        // The conversion should return an equal ZonedDateTime (implementation may return the same instance)
        assertThat(actualFromZdt, Matchers.equalTo(sourceZdt));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The original test attempted to pass an {@link OffsetDateTime} directly to the method,
 * which caused a {@code ClassCastException} because the implementation expects a
 * {@link java.sql.Timestamp} (or delegates to a {@link Converter}).  This fixed version
 * uses a {@code Timestamp} for the direct‑conversion case and keeps the null‑handling
 * and delegation tests unchanged.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------------
        // 1. Verify conversion from java.sql.Timestamp to OffsetDateTime.
        // --------------------------------------------------------------------
        Timestamp sourceTimestamp = Timestamp.valueOf("2023-05-10 15:30:00");
        OffsetDateTime expected = sourceTimestamp.toInstant().atOffset(ZoneOffset.UTC);

        OffsetDateTime directResult = TimestampConversions.toOffsetDateTime(sourceTimestamp, null);
        assertNotNull("Conversion result should not be null", directResult);
        assertEquals("Converted OffsetDateTime should match the expected instant",
                expected, directResult);

        // --------------------------------------------------------------------
        // 2. Verify that a null source yields null (graceful handling).
        // --------------------------------------------------------------------
        OffsetDateTime nullResult = TimestampConversions.toOffsetDateTime(null, null);
        assertNull("A null source should result in a null OffsetDateTime", nullResult);

        // --------------------------------------------------------------------
        // 3. Verify delegation to a Converter for an unsupported type (e.g., String).
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        String sourceString = "2023-05-10T15:30:00Z";

        // Configure the mock to return the expected OffsetDateTime when asked.
        Mockito.when(mockConverter.convert(sourceString, OffsetDateTime.class)).thenReturn(expected);

        // Call the method under test with the String source and the mock Converter.
        OffsetDateTime delegatedResult = TimestampConversions.toOffsetDateTime(sourceString, mockConverter);

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(sourceString, OffsetDateTime.class);

        // Assert that the result matches the value supplied by the mock.
        assertThat("When the source type is not directly supported, the method should delegate to the Converter",
                delegatedResult, is(expected));
    }
}

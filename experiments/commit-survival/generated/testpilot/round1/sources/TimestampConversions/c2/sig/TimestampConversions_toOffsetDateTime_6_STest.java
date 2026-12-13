package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_STest {

    @Test
    public void testToOffsetDateTime() {
        // Prepare a known OffsetDateTime instance for expectations.
        OffsetDateTime expected = OffsetDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneOffset.UTC);

        // --------------------------------------------------------------------
        // 1. Verify that a plain OffsetDateTime is returned unchanged (no conversion).
        // --------------------------------------------------------------------
        OffsetDateTime directResult = TimestampConversions.toOffsetDateTime(expected, null);
        assertSame("When the source is already an OffsetDateTime it should be returned unchanged",
                expected, directResult);

        // --------------------------------------------------------------------
        // 2. Verify that a null source yields null (graceful handling).
        // --------------------------------------------------------------------
        OffsetDateTime nullResult = TimestampConversions.toOffsetDateTime(null, null);
        assertNull("A null source should result in a null OffsetDateTime", nullResult);

        // --------------------------------------------------------------------
        // 3. Verify delegation to a Converter for an unsupported type (e.g., String).
        // --------------------------------------------------------------------
        // Create a mock Converter that will be asked to convert the String to OffsetDateTime.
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

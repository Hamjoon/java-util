package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 */
public class NumberConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a mock Converter that always returns the same ZonedDateTime
        Converter converter = Mockito.mock(Converter.class);
        ZonedDateTime zoned = ZonedDateTime.of(
                2023, 5, 10,
                15, 30, 0, 0,
                ZoneId.of("America/New_York"));
        // The method under test will pass a Number (we use Long) to the converter,
        // so we match any Number argument.
        Mockito.when(converter.convert(Mockito.any(Number.class), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(zoned);

        // Act – invoke the method under test with a Number (Long) source
        Long source = 123L; // the actual value is irrelevant because the mock returns a fixed result
        OffsetDateTime result = NumberConversions.toOffsetDateTime(source, converter);

        // Assert – the result must be the OffsetDateTime equivalent of the mocked ZonedDateTime
        assertEquals(zoned.toOffsetDateTime(), result);

        // Additional sanity check: a null source should yield null (the implementation forwards to
        // toZonedDateTime which returns null for a null argument).
        OffsetDateTime nullResult = NumberConversions.toOffsetDateTime(null, converter);
        assertNull(nullResult);
    }
}

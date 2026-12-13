package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import com.cedarsoftware.util.convert.Converter;
import org.mockito.Mockito;

/**
 * Tests for {@link ZonedDateTimeConversions#toLong(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLong_1_STest {

    @Test
    public void testToLong() {
        // Arrange: a known ZonedDateTime in UTC
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));
        long expectedEpochMilli = zdt.toInstant().toEpochMilli();

        // The method under test does not use the Converter for ZonedDateTime inputs,
        // but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert the ZonedDateTime to a long
        long actualEpochMilli = ZonedDateTimeConversions.toLong(zdt, mockConverter);

        // Assert: the conversion yields the correct epoch milliseconds
        assertEquals("The epoch milliseconds should match the ZonedDateTime instant", expectedEpochMilli, actualEpochMilli);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link LocalDateConversions#toZonedDateTime(Object, Converter)}.
 * The current implementation does not support {@link ZonedDateTime} as an input
 * and throws a {@link ClassCastException}. This test verifies that behaviour.
 */
public class LocalDateConversions_toZonedDateTime_4_STest {

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTimeThrowsClassCastException() {
        // Arrange: a ZonedDateTime instance and a mock Converter (not used in this path)
        ZonedDateTime now = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method – should throw ClassCastException
        LocalDateConversions.toZonedDateTime(now, mockConverter);
    }
}

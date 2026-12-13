package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import com.cedarsoftware.util.convert.Converter;

/**
 * Tests for {@link LocalDateConversions#toZonedDateTime(Object, Converter)}.
 * The test verifies that when a {@link ZonedDateTime} instance is supplied,
 * the method returns the same instance (i.e., it performs a no‑op conversion).
 */
public class LocalDateConversions_toZonedDateTime_4_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a ZonedDateTime instance and a mock Converter (not used in this path)
        ZonedDateTime now = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion method
        ZonedDateTime result = LocalDateConversions.toZonedDateTime(now, mockConverter);

        // Assert: the result should be the same instance (or at least equal)
        assertSame("The conversion should return the original ZonedDateTime instance", now, result);
        assertEquals("The returned ZonedDateTime should be equal to the original", now, result);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Collections;

/**
 * Tests for {@link ZonedDateTimeConversions#toLocalTime(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toLocalTime_6_STest {

    @Test
    public void testToLocalTime() {
        // -----------------------------------------------------------------
        // Prepare a mock Converter that safely handles calls made by the
        // implementation (e.g., getOptions()) and also provides a fallback
        // conversion for an unknown type.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation queries the options map; an empty map is sufficient.
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // Fallback conversion for an unknown object type.
        Object unknown = new Object();
        LocalTime expectedFallback = LocalTime.of(1, 2, 3);
        Mockito.when(mockConverter.convert(unknown, LocalTime.class)).thenReturn(expectedFallback);

        // -----------------------------------------------------------------
        // 1. Direct conversion from ZonedDateTime
        // -----------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 14, 30, 45, 0, ZoneId.of("UTC"));
        LocalTime fromZdt = ZonedDateTimeConversions.toLocalTime(zdt, mockConverter);
        assertEquals(LocalTime.of(14, 30, 45), fromZdt);

        // -----------------------------------------------------------------
        // 2. Conversion from a valid time string
        // -----------------------------------------------------------------
        String timeString = "23:59:59";
        LocalTime fromString = ZonedDateTimeConversions.toLocalTime(timeString, mockConverter);
        assertEquals(LocalTime.of(23, 59, 59), fromString);

        // -----------------------------------------------------------------
        // 3. Null input should return null (no NPE because we pass a non‑null converter)
        // -----------------------------------------------------------------
        assertNull(ZonedDateTimeConversions.toLocalTime(null, mockConverter));

        // -----------------------------------------------------------------
        // 4. Fallback conversion using the mocked Converter for an unknown type
        // -----------------------------------------------------------------
        LocalTime fromUnknown = ZonedDateTimeConversions.toLocalTime(unknown, mockConverter);
        assertEquals(expectedFallback, fromUnknown);
    }
}

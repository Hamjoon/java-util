package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // Create a mock Converter that safely returns an empty options map.
        // This prevents a NullPointerException inside OffsetDateTimeConversions when it
        // tries to call converter.getOptions().
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // 1. Direct conversion from OffsetDateTime – should return its LocalTime component.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // date part (ignored)
                14, 30, 15, 0,            // time part
                ZoneOffset.ofHours(-5));  // offset (ignored)

        LocalTime fromOffsetDateTime = OffsetDateTimeConversions.toLocalTime(offsetDateTime, mockConverter);
        assertEquals(LocalTime.of(14, 30, 15), fromOffsetDateTime);

        // 2. Conversion from a String using a supplied Converter.
        // The method should delegate to the Converter when the source object is not a known temporal type.
        String timeString = "09:15:45";
        LocalTime expectedFromString = LocalTime.of(9, 15, 45);
        Mockito.when(mockConverter.convert(timeString, LocalTime.class)).thenReturn(expectedFromString);

        LocalTime fromString = OffsetDateTimeConversions.toLocalTime(timeString, mockConverter);
        assertSame("Should return the value supplied by the mock converter", expectedFromString, fromString);
        Mockito.verify(mockConverter).convert(timeString, LocalTime.class);

        // 3. Null input should safely return null (no NPE).
        assertNull("Null source should produce null result", OffsetDateTimeConversions.toLocalTime(null, mockConverter));
    }
}

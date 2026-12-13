package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toLocalTime_5_STest {

    @Test
    public void testToLocalTime() {
        // --------------------------------------------------------------------
        // 1️⃣  Conversion from an OffsetDateTime – the method should drop the
        //     offset and return the LocalTime component unchanged.
        // --------------------------------------------------------------------
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // date part (ignored)
                14, 30, 45, 123_456_789,   // time part
                ZoneOffset.ofHours(2));    // offset (ignored)

        // a mock Converter is required because the implementation calls
        // converter.getOptions() even when the source type is already handled.
        Converter mockConverter = Mockito.mock(Converter.class);
        // stub getOptions() to avoid NPE – the actual value is irrelevant here.
        Mockito.when(mockConverter.getOptions()).thenReturn(null);

        LocalTime expectedFromOffsetDateTime = LocalTime.of(14, 30, 45, 123_456_789);
        LocalTime actualFromOffsetDateTime = OffsetDateTimeConversions.toLocalTime(offsetDateTime, mockConverter);
        assertEquals("OffsetDateTime should be converted to its LocalTime component",
                expectedFromOffsetDateTime, actualFromOffsetDateTime);

        // --------------------------------------------------------------------
        // 2️⃣  Conversion from a plain String – the method delegates to the
        //     supplied Converter when it cannot handle the input type itself.
        // --------------------------------------------------------------------
        String timeString = "09:15:30";
        LocalTime expectedFromString = LocalTime.of(9, 15, 30);
        Mockito.when(mockConverter.convert(timeString, LocalTime.class))
               .thenReturn(expectedFromString);

        LocalTime actualFromString = OffsetDateTimeConversions.toLocalTime(timeString, mockConverter);
        assertEquals("String should be converted via the provided Converter",
                expectedFromString, actualFromString);
        Mockito.verify(mockConverter).convert(timeString, LocalTime.class);

        // --------------------------------------------------------------------
        // 3️⃣  Null handling – a null source should result in a null return value,
        //     regardless of the Converter supplied.
        // --------------------------------------------------------------------
        assertNull("Null input must yield null output",
                OffsetDateTimeConversions.toLocalTime(null, mockConverter));
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a mock Converter that will return a known ZonedDateTime for any non‑ZonedDateTime input
        ZonedDateTime expectedFromString = ZonedDateTime.of(2022, 5, 10, 12, 30, 0, 0, ZoneId.of("UTC"));
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(expectedFromString);

        // 1️⃣ When the source object is a LocalDateTime, the method should convert it to a ZonedDateTime
        //    using the system default zone and must NOT invoke the supplied Converter.
        LocalDateTime sourceLdt = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        ZonedDateTime resultFromLdt = LocalDateTimeConversions.toZonedDateTime(sourceLdt, mockConverter);
        ZonedDateTime expectedFromLdt = sourceLdt.atZone(ZoneId.systemDefault());
        assertEquals("Conversion from LocalDateTime should use the system default zone",
                     expectedFromLdt, resultFromLdt);
        // Verify that the converter was NOT called for a LocalDateTime input
        Mockito.verify(mockConverter, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // 2️⃣ When the source object is NOT a LocalDateTime (e.g., a String), the method should delegate
        //    to the Converter, which in this test returns a predefined ZonedDateTime.
        String sourceString = "2022-05-10T12:30:00Z"; // value is irrelevant – mock will supply the result
        ZonedDateTime resultFromString = LocalDateTimeConversions.toZonedDateTime(sourceString, mockConverter);
        assertEquals("Should return the ZonedDateTime supplied by the mock Converter", 
                     expectedFromString, resultFromString);
        // Verify that the converter was called exactly once with the given string and target type
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(sourceString, ZonedDateTime.class);
    }
}

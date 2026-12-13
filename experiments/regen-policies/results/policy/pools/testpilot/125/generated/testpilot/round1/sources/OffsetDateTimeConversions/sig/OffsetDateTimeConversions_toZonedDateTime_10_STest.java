package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class OffsetDateTimeConversions_toZonedDateTime_10_STest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // 1) When the source object is an OffsetDateTime the method
        //    should convert it to a ZonedDateTime using the system default
        //    zone and must NOT invoke the supplied Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        OffsetDateTime offset = OffsetDateTime.of(2023, 5, 10,
                12, 30, 45, 0, ZoneOffset.ofHours(2));

        ZonedDateTime expectedFromOffset = offset.atZoneSameInstant(ZoneId.systemDefault());

        ZonedDateTime resultFromOffset = OffsetDateTimeConversions.toZonedDateTime(offset, mockConverter);
        assertEquals("Conversion from OffsetDateTime should match expected ZonedDateTime",
                expectedFromOffset, resultFromOffset);

        // No interaction with the converter for this branch
        Mockito.verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) When the source object is NOT a ZonedDateTime or OffsetDateTime
        //    the method should delegate to the Converter and return whatever
        //    the Converter supplies.
        // ------------------------------------------------------------
        Object arbitrarySource = "2023-05-10T12:30:45+02:00";
        ZonedDateTime stubResult = ZonedDateTime.of(2023, 5, 10,
                12, 30, 45, 0, ZoneId.of("Europe/Paris"));

        // configure the mock to return the stubResult for the given arguments
        Mockito.when(mockConverter.convert(arbitrarySource, ZonedDateTime.class))
               .thenReturn(stubResult);

        ZonedDateTime resultFromConverter = OffsetDateTimeConversions.toZonedDateTime(arbitrarySource, mockConverter);
        assertSame("When delegating, the method should return the Converter's result",
                stubResult, resultFromConverter);

        // verify that the converter was called exactly once with the expected parameters
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(arbitrarySource, ZonedDateTime.class);
    }
}

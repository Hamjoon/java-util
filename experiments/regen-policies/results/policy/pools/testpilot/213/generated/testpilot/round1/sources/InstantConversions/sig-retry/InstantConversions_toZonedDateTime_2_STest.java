package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class InstantConversions_toZonedDateTime_2_STest {

    @Test
    public void testToZonedDateTime() {
        // -------------------------------------------------
        // 1) Direct conversion from Instant – the Converter must NOT be invoked.
        // -------------------------------------------------
        // Mock the Converter and its options so that the method can obtain a ZoneId
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        Instant now = Instant.now();
        ZonedDateTime expectedFromInstant = now.atZone(ZoneId.systemDefault());

        ZonedDateTime resultFromInstant = InstantConversions.toZonedDateTime(now, mockConverter);
        assertEquals("Instant should be converted to ZonedDateTime using the system default zone",
                     expectedFromInstant, resultFromInstant);
        // verify that the mock Converter was never used for a direct Instant conversion
        verifyNoInteractions(mockConverter);

        // -------------------------------------------------
        // 2) Fallback conversion – when the source object is not a known type,
        //    the method should delegate to the supplied Converter.
        // -------------------------------------------------
        Object unknownSource = new Object();
        ZonedDateTime fallbackZdt = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneId.of("UTC"));
        // configure the mock to return the fallback ZonedDateTime when asked
        when(mockConverter.convert(unknownSource, ZonedDateTime.class)).thenReturn(fallbackZdt);

        ZonedDateTime resultFromFallback = InstantConversions.toZonedDateTime(unknownSource, mockConverter);
        assertSame("When source type is unknown, the method should return the value supplied by the Converter",
                   fallbackZdt, resultFromFallback);
        // verify that the Converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(unknownSource, ZonedDateTime.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toLocalDateTime_4_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // 1. Direct conversion from a ZonedDateTime instance – no Converter needed.
        // -----------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        LocalDateTime expected = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        LocalDateTime resultFromZdt = ZonedDateTimeConversions.toLocalDateTime(zdt, null);
        assertEquals("Conversion from ZonedDateTime should drop the zone", expected, resultFromZdt);

        // -----------------------------------------------------------------
        // 2. Conversion from a LocalDateTime instance – should be returned unchanged.
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        LocalDateTime resultFromLdt = ZonedDateTimeConversions.toLocalDateTime(ldt, null);
        assertSame("When the source is already a LocalDateTime it should be returned as‑is", ldt, resultFromLdt);

        // -----------------------------------------------------------------
        // 3. Conversion from a String using a mocked Converter.
        //    The mock pretends to turn the String into a ZonedDateTime,
        //    after which the method should return the corresponding LocalDateTime.
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T15:30:45Z";
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(isoString), eq(ZonedDateTime.class))).thenReturn(zdt);

        LocalDateTime resultFromString = ZonedDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("String should be converted via the supplied Converter and then to LocalDateTime",
                     expected, resultFromString);

        // Verify that the mock was used exactly once with the expected arguments.
        verify(mockConverter, times(1)).convert(eq(isoString), eq(ZonedDateTime.class));
        verifyNoMoreInteractions(mockConverter);
    }
}

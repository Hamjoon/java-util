package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Date;
import org.mockito.Mockito;

public class ZonedDateTimeConversions_toDate_12_STest {

    @Test
    public void testToDate() {
        // ----- Scenario 1: direct ZonedDateTime conversion -----
        ZonedDateTime zdt = ZonedDateTime.of(
                2023, 5, 10,               // year, month, day
                15, 30, 45, 123_000_000,   // hour, minute, second, nano
                ZoneId.of("UTC"));         // zone
        Date expectedFromZdt = Date.from(zdt.toInstant());

        // Use a mock Converter – it should NOT be invoked for a ZonedDateTime input
        Converter mockConverter = Mockito.mock(Converter.class);
        Date actualFromZdt = ZonedDateTimeConversions.toDate(zdt, mockConverter);

        assertEquals("ZonedDateTime should be converted to the exact same instant as Date",
                expectedFromZdt, actualFromZdt);
        // Verify that the mock converter was never called
        Mockito.verifyNoInteractions(mockConverter);

        // ----- Scenario 2: fallback to provided Converter for non‑ZonedDateTime -----
        Converter fallbackConverter = Mockito.mock(Converter.class);
        Date fallbackDate = new Date(0L); // epoch
        Mockito.when(fallbackConverter.convert("fallback", Date.class)).thenReturn(fallbackDate);

        Date actualFallback = ZonedDateTimeConversions.toDate("fallback", fallbackConverter);

        assertSame("When the source is not a ZonedDateTime, the supplied Converter should be used",
                fallbackDate, actualFallback);
        Mockito.verify(fallbackConverter).convert("fallback", Date.class);
    }
}

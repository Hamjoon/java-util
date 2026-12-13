package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // 1. Direct conversion from ZonedDateTime → OffsetDateTime
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("Europe/Paris"));
        OffsetDateTime expectedFromZdt = zdt.toOffsetDateTime();
        OffsetDateTime resultFromZdt = ZonedDateTimeConversions.toOffsetDateTime(zdt, null);
        assertEquals("ZonedDateTime should be converted to the equivalent OffsetDateTime", expectedFromZdt, resultFromZdt);

        // 2. Pass‑through when the object is already an OffsetDateTime
        OffsetDateTime alreadyOffset = OffsetDateTime.now();
        OffsetDateTime resultFromOffset = ZonedDateTimeConversions.toOffsetDateTime(alreadyOffset, null);
        assertSame("Already an OffsetDateTime should be returned unchanged", alreadyOffset, resultFromOffset);

        // 3. Delegation to a Converter for an unsupported type (e.g., java.util.Date)
        Date date = new Date(0L); // epoch
        // OffsetDateTime.ofInstant already returns an OffsetDateTime, no extra conversion needed
        OffsetDateTime expectedFromDate = OffsetDateTime.ofInstant(date.toInstant(), ZoneId.of("UTC"));
        @SuppressWarnings("unchecked")
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(date, OffsetDateTime.class)).thenReturn(expectedFromDate);

        OffsetDateTime resultFromDate = ZonedDateTimeConversions.toOffsetDateTime(date, mockConverter);
        assertEquals("Converter should be used for unsupported types", expectedFromDate, resultFromDate);
        verify(mockConverter, times(1)).convert(date, OffsetDateTime.class);
    }
}

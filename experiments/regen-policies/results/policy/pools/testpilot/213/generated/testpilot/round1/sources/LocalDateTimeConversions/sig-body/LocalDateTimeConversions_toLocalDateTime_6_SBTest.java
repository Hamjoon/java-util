package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // 1. Directly passing a LocalDateTime should return the same instance (value‑wise)
        LocalDateTime now = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        LocalDateTime resultFromLdt = LocalDateTimeConversions.toLocalDateTime(now, null);
        assertEquals(now, resultFromLdt);

        // 2. Passing a ZonedDateTime should drop the zone and keep the local date‑time
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneId.of("UTC"));
        LocalDateTime expectedFromZdt = LocalDateTime.of(2023, 5, 10, 15, 30);
        LocalDateTime resultFromZdt = LocalDateTimeConversions.toLocalDateTime(zdt, null);
        assertEquals(expectedFromZdt, resultFromZdt);

        // 3. Passing a String that the Converter can turn into a ZonedDateTime
        String isoString = "2023-05-10T15:30:00";
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(zdt);

        LocalDateTime resultFromString = LocalDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertThat(resultFromString, is(expectedFromZdt));

        // Verify that the mock was used exactly once
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(isoString, ZonedDateTime.class);
    }
}

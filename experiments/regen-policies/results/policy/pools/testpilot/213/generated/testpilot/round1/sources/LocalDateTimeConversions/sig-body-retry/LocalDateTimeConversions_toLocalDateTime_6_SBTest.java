package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.Collections;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link LocalDateTimeConversions#toLocalDateTime(Object, Converter)}.
 *
 * The original test passed {@code null} as the {@link Converter} argument, which caused a
 * {@code NullPointerException} because the implementation accesses {@code converter.getOptions()}.
 * This version supplies a mock {@code Converter} that returns a non‑null options map (an empty map)
 * and stubs the conversion of a {@code String} to a {@code ZonedDateTime}.
 */
public class LocalDateTimeConversions_toLocalDateTime_6_SBTest {

    @Test
    public void testToLocalDateTime() {
        // --------------------------------------------------------------------
        // Arrange – a mock Converter that never returns null for getOptions()
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // --------------------------------------------------------------------
        // 1. Directly passing a LocalDateTime should return the same value
        // --------------------------------------------------------------------
        LocalDateTime now = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        LocalDateTime resultFromLdt = LocalDateTimeConversions.toLocalDateTime(now, mockConverter);
        assertEquals("LocalDateTime should be returned unchanged", now, resultFromLdt);

        // --------------------------------------------------------------------
        // 2. Passing a ZonedDateTime should drop the zone and keep the local part
        // --------------------------------------------------------------------
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneId.of("UTC"));
        LocalDateTime expectedFromZdt = LocalDateTime.of(2023, 5, 10, 15, 30);
        LocalDateTime resultFromZdt = LocalDateTimeConversions.toLocalDateTime(zdt, mockConverter);
        assertEquals("ZonedDateTime should be converted to its LocalDateTime part", expectedFromZdt, resultFromZdt);

        // --------------------------------------------------------------------
        // 3. Passing a String that the Converter can turn into a ZonedDateTime
        // --------------------------------------------------------------------
        String isoString = "2023-05-10T15:30:00";
        // Stub the conversion of the String to the previously created ZonedDateTime
        Mockito.when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(zdt);

        LocalDateTime resultFromString = LocalDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertThat("String should be converted via the mock Converter to the expected LocalDateTime",
                resultFromString, is(expectedFromZdt));

        // Verify that the mock was used exactly once for the String conversion
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(isoString, ZonedDateTime.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.MonthDay;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toMonthDay_17_SBTest {

    @Test
    public void testToMonthDay() {
        // Original ZonedDateTime: 2023‑12‑31 23:00 at offset -02:00
        ZonedDateTime original = ZonedDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneId.of("-02:00"));

        // Mock the Converter and supply Options that return target ZoneId +02:00
        Converter converter = mock(Converter.class);
        Options options = new Options(ZoneId.of("+02:00"));
        when(converter.getOptions()).thenReturn(options);

        // Perform the conversion
        MonthDay result = ZonedDateTimeConversions.toMonthDay(original, converter);

        // The instant 2023‑12‑31T23:00‑02:00 is 2024‑01‑01T03:00+02:00,
        // so the resulting MonthDay should be January 1.
        MonthDay expected = MonthDay.of(1, 1);
        assertEquals("MonthDay should reflect the date after zone conversion", expected, result);
    }
}

/**
 * Minimal stub of the missing {@code com.cedarsoftware.util.convert.Options} class.
 * It only provides the {@code getZoneId()} method required for the test.
 */
class Options {
    private final ZoneId zoneId;

    Options(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    ZoneId getZoneId() {
        return zoneId;
    }
}

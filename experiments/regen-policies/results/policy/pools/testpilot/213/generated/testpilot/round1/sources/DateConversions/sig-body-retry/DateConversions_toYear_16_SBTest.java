package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Year;
import java.time.ZoneId;
import java.util.Date;

import static org.junit.Assert.assertEquals;

public class DateConversions_toYear_16_SBTest {

    @Test
    public void testToYear() {
        // Arrange – create a mock Converter that returns a mock Options with a controllable ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Use the epoch (1970‑01‑01T00:00:00Z) as a deterministic source date
        Date epoch = new Date(0L);

        // ---- Scenario 1: UTC zone (should yield year 1970) ----
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        Year yearUtc = DateConversions.toYear(epoch, converter);
        assertEquals(Year.of(1970), yearUtc);

        // ---- Scenario 2: America/Los_Angeles zone (UTC‑08:00, should yield year 1969) ----
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/Los_Angeles"));
        Year yearLa = DateConversions.toYear(epoch, converter);
        assertEquals(Year.of(1969), yearLa);
    }
}

/**
 * Minimal stub of the library's Options class used only for this test.
 * It provides the getZoneId() method required by DateConversions.
 */
class Options {
    public ZoneId getZoneId() {
        return null;
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

public class LocalDateTimeConversions_toDouble_5_SBTest {

    @Test
    public void testToDouble() {
        // ------------------------------------------------------------
        // Scenario 1: Convert a LocalDateTime using a mocked Converter.
        // ------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 1, 2, 3, 4, 5, 123_000_000);
        Instant expectedInstant = ldt.toInstant(ZoneOffset.UTC);

        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        // The conversion contract: convert(LocalDateTime, Instant.class) -> expectedInstant
        Mockito.when(converter.convert(Mockito.eq(ldt), Mockito.eq(Instant.class)))
               .thenReturn(expectedInstant);

        double actualFromLdt = LocalDateTimeConversions.toDouble(ldt, converter);
        double expectedFromInstant = InstantConversions.toDouble(expectedInstant, converter);
        assertEquals("LocalDateTime should be converted to the same double as its Instant representation",
                     expectedFromInstant, actualFromLdt, 0.0);

        // ------------------------------------------------------------
        // Scenario 2: Pass an Instant directly with a null Converter.
        // ------------------------------------------------------------
        Instant instant = Instant.now();
        double actualFromInstant = LocalDateTimeConversions.toDouble(instant, null);
        double expectedDirect = InstantConversions.toDouble(instant, null);
        assertEquals("Passing an Instant directly should yield the same double as InstantConversions",
                     expectedDirect, actualFromInstant, 0.0);
    }
}

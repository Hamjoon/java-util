package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.*;

public class LocalDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Use a real Converter instance with default options.
        // The default Converter knows how to turn a LocalDateTime into a ZonedDateTime
        // (using the system default time‑zone), which is sufficient for this test.
        Converter simpleConverter = new Converter(new ConverterOptions());

        // 1) Convert a LocalDateTime – the result should be the same instant as the ZonedDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        ZonedDateTime expectedZdt = ZonedDateTime.of(ldt, ZoneId.systemDefault());
        Instant expectedInstant = expectedZdt.toInstant();

        Instant actualInstantFromLdt = LocalDateTimeConversions.toInstant(ldt, simpleConverter);
        assertEquals("Instant derived from LocalDateTime should match expected",
                     expectedInstant, actualInstantFromLdt);

        // 2) Convert a ZonedDateTime directly – the method should simply return its instant
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Instant expectedInstantFromZdt = zdt.toInstant();

        Instant actualInstantFromZdt = LocalDateTimeConversions.toInstant(zdt, simpleConverter);
        assertEquals("Instant derived from ZonedDateTime should be unchanged",
                     expectedInstantFromZdt, actualInstantFromZdt);
    }
}

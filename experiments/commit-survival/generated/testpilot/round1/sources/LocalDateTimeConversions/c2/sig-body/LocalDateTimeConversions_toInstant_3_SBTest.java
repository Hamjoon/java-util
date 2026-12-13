package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.*;
import java.util.*;

public class LocalDateTimeConversions_toInstant_3_SBTest {

    @Test
    public void testToInstant() {
        // Prepare a simple Converter that knows how to turn a LocalDateTime into a ZonedDateTime
        Converter simpleConverter = new Converter() {
            @Override
            @SuppressWarnings("unchecked")
            public <T> T convert(Object from, Class<T> to) {
                if (from instanceof LocalDateTime && to == ZonedDateTime.class) {
                    // Use the system default zone for conversion
                    return (T) ZonedDateTime.of((LocalDateTime) from, ZoneId.systemDefault());
                }
                if (from instanceof ZonedDateTime && to == ZonedDateTime.class) {
                    return (T) from;
                }
                throw new IllegalArgumentException("Unsupported conversion");
            }
        };

        // 1) Convert a LocalDateTime – the result should be the same instant as the ZonedDateTime
        LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
        ZonedDateTime expectedZdt = ZonedDateTime.of(ldt, ZoneId.systemDefault());
        Instant expectedInstant = expectedZdt.toInstant();

        Instant actualInstantFromLdt = LocalDateTimeConversions.toInstant(ldt, simpleConverter);
        assertEquals("Instant derived from LocalDateTime should match expected", expectedInstant, actualInstantFromLdt);

        // 2) Convert a ZonedDateTime directly – the method should simply return its instant
        ZonedDateTime zdt = ZonedDateTime.of(2021, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
        Instant expectedInstantFromZdt = zdt.toInstant();

        Instant actualInstantFromZdt = LocalDateTimeConversions.toInstant(zdt, simpleConverter);
        assertEquals("Instant derived from ZonedDateTime should be unchanged", expectedInstantFromZdt, actualInstantFromZdt);
    }
}

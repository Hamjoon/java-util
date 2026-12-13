package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toLocalDate(Object, Converter)}.
 */
public class InstantConversions_toLocalDate_14_STest {

    @Test
    public void testToLocalDate() {
        // a mock Converter – not used for the types we test, but required by the signature
        Converter converter = Mockito.mock(Converter.class);

        // 1) When the source object is already a LocalDate it should be returned unchanged
        LocalDate original = LocalDate.of(2023, 5, 17);
        assertEquals("LocalDate should be returned unchanged", original,
                InstantConversions.toLocalDate(original, converter));

        // 2) Convert an Instant to a LocalDate (UTC based conversion)
        Instant instant = Instant.parse("2023-05-17T12:34:56Z");
        LocalDate expected = LocalDate.of(2023, 5, 17);
        assertEquals("Instant should be converted to the correct LocalDate", expected,
                InstantConversions.toLocalDate(instant, converter));

        // 3) Convert a java.util.Date (which wraps the same instant) to a LocalDate
        Date date = Date.from(instant);
        assertEquals("Date should be converted to the correct LocalDate", expected,
                InstantConversions.toLocalDate(date, converter));
    }
}

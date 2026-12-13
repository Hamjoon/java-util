package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;
import java.time.ZonedDateTime;

/**
 * Fixed test for {@link StringConversions#toLocalTime(String, Converter)}.
 * The original test used a Mockito mock for {@link Converter}, which caused a
 * {@code NullPointerException} because {@code Converter.getOptions()} returned
 * {@code null}. This version uses a real {@code Converter} instance, ensuring
 * that the internal {@code ConverterOptions} are properly initialized.
 */
public class StringConversions_toLocalTime_31_SBTest {

    @Test
    public void testToLocalTime() {
        // Use a real Converter instance instead of a mock to avoid NPE
        Converter converter = new Converter();

        // 1. Direct LocalTime parsing succeeds
        String simpleTime = "12:34:56";
        LocalTime expectedSimple = LocalTime.of(12, 34, 56);
        LocalTime resultSimple = StringConversions.toLocalTime(simpleTime, converter);
        assertEquals("Simple LocalTime string should be parsed directly",
                     expectedSimple, resultSimple);

        // 2. Fallback to ZonedDateTime parsing – string includes date and zone
        String zonedString = "2023-01-01T15:45:30+02:00[Europe/Paris]";
        // Expected LocalTime is the time part of the ZonedDateTime (15:45:30)
        ZonedDateTime zdt = ZonedDateTime.parse(zonedString);
        LocalTime expectedFromZdt = zdt.toLocalTime();
        LocalTime resultFromZdt = StringConversions.toLocalTime(zonedString, converter);
        assertEquals("String not parsable as LocalTime should fall back to ZonedDateTime",
                     expectedFromZdt, resultFromZdt);

        // 3. Completely unparsable string should return null
        String badString = "not-a-time-at-all";
        LocalTime resultBad = StringConversions.toLocalTime(badString, converter);
        assertNull("Unparsable string should result in null", resultBad);
    }
}

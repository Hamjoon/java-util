package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link StringConversions#toOffsetDateTime(Object, Converter)}.
 */
public class StringConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange
        Converter converter = new Converter(new ConverterOptions());

        // 1. Convert a ISO‑8601 string with an explicit offset.
        String isoString = "2023-08-15T12:34:56+02:00";
        OffsetDateTime fromString = StringConversions.toOffsetDateTime(isoString, converter);

        // Assert the conversion produced the expected OffsetDateTime.
        assertNotNull("Conversion of a valid ISO‑8601 string should not be null", fromString);
        assertEquals(2023, fromString.getYear());
        assertEquals(8, fromString.getMonthValue());
        assertEquals(15, fromString.getDayOfMonth());
        assertEquals(12, fromString.getHour());
        assertEquals(34, fromString.getMinute());
        assertEquals(56, fromString.getSecond());
        assertEquals(ZoneOffset.ofHours(2), fromString.getOffset());

        // 2. Pass an already‑created OffsetDateTime – the method should return an equal value.
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime fromOffsetDateTime = StringConversions.toOffsetDateTime(now, converter);
        assertEquals("Passing an OffsetDateTime should return an equal OffsetDateTime", now, fromOffsetDateTime);

        // 3. Pass a null source – the method should return null.
        assertNull("Passing null should result in null", StringConversions.toOffsetDateTime(null, converter));
    }
}

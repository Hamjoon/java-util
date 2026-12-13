package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.MonthDay;
import java.time.format.DateTimeParseException;

import static org.junit.Assert.*;

public class StringConversions_toMonthDay_21_STest {

    @Test
    public void testToMonthDay() {
        // Arrange – a mock Converter (not used by the parsing logic but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal string parsing (ISO‑like "MM-dd")
        MonthDay md1 = StringConversions.toMonthDay("02-14", mockConverter);
        assertEquals(MonthDay.of(2, 14), md1);

        // 2. Parsing with a different separator ("/")
        MonthDay md2 = StringConversions.toMonthDay("12/25", mockConverter);
        assertEquals(MonthDay.of(12, 25), md2);

        // 3. Null input should yield null (convention used by other conversion methods)
        assertNull("Null input should result in null", StringConversions.toMonthDay(null, mockConverter));

        // 4. Invalid format should result in an exception (IllegalArgumentException or DateTimeParseException)
        try {
            StringConversions.toMonthDay("invalid-format", mockConverter);
            fail("Expected an exception for an invalid month‑day string");
        } catch (IllegalArgumentException | DateTimeParseException expected) {
            // Expected path – test passes
        }
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link ZonedDateTimeConversions#toString(Object, Converter)}.
 */
public class ZonedDateTimeConversions_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter (the method under test does not use it for ZonedDateTime)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Normal ZonedDateTime conversion
        ZonedDateTime now = ZonedDateTime.of(2023, 5, 17, 12, 34, 56, 0, ZoneId.of("UTC"));
        String expected = now.toString();                     // ISO‑8601 format
        String actual = ZonedDateTimeConversions.toString(now, mockConverter);
        assertEquals("ZonedDateTime should be converted to its ISO‑8601 string representation",
                     expected, actual);
    }

    @Test
    public void testToString_NullInput() {
        // Arrange – a mock Converter
        Converter mockConverter = Mockito.mock(Converter.class);

        // 2) Null handling – the current implementation throws NPE, so we assert that behavior
        assertThrows(NullPointerException.class,
                     () -> ZonedDateTimeConversions.toString(null, mockConverter));
    }
}

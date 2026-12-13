package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 */
public class DateConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // 1. Null source should return null (regardless of converter)
        assertNull("Null source must produce null", DateConversions.toZonedDateTime(null, null));

        // 2. If the source is already a ZonedDateTime it should be returned unchanged
        ZonedDateTime now = ZonedDateTime.now();
        assertSame("Already a ZonedDateTime should be returned as‑is", now,
                DateConversions.toZonedDateTime(now, null));

        // 3. Conversion of a java.util.Date via a supplied Converter
        Date javaDate = new Date(); // current instant
        ZonedDateTime expected = ZonedDateTime.ofInstant(javaDate.toInstant(), ZoneId.systemDefault());

        // Mock a Converter that knows how to turn a Date into a ZonedDateTime
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(javaDate, ZonedDateTime.class)).thenReturn(expected);

        ZonedDateTime actual = DateConversions.toZonedDateTime(javaDate, mockConverter);
        assertEquals("Converted ZonedDateTime must match expected value", expected, actual);
        // Verify that the converter was actually invoked with the correct arguments
        Mockito.verify(mockConverter).convert(javaDate, ZonedDateTime.class);
    }
}

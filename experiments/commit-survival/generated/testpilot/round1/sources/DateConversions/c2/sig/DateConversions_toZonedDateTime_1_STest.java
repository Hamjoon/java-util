package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyZeroInteractions;
import static org.mockito.Mockito.when;

public class DateConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // 1️⃣ When the source object is already a ZonedDateTime it should be returned unchanged
        ZonedDateTime now = ZonedDateTime.now();
        Converter mockConverter = Mockito.mock(Converter.class);
        ZonedDateTime resultFromZdt = DateConversions.toZonedDateTime(now, mockConverter);
        assertSame("Should return the same ZonedDateTime instance when already a ZonedDateTime", now, resultFromZdt);
        verifyZeroInteractions(mockConverter); // no conversion should be attempted

        // 2️⃣ When the source object is a String the method should delegate to the supplied Converter
        String isoString = "2020-01-01T12:34:56+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);
        when(mockConverter.convert(isoString, ZonedDateTime.class)).thenReturn(expected);

        ZonedDateTime resultFromString = DateConversions.toZonedDateTime(isoString, mockConverter);
        assertEquals("Converter should produce the expected ZonedDateTime from a String", expected, resultFromString);
        verify(mockConverter).convert(isoString, ZonedDateTime.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ZonedDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ZonedDateTimeConversions_toString_15_STest {

    @Test
    public void testToString() {
        // Arrange – a mock Converter that should never be invoked for a plain ZonedDateTime
        Converter mockConverter = Mockito.mock(Converter.class);

        // A deterministic ZonedDateTime instance
        ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 12, 34, 56, 0, ZoneId.of("UTC"));

        // Act – convert the ZonedDateTime to a String
        String result = ZonedDateTimeConversions.toString(zdt, mockConverter);

        // Assert – the result must be the standard ISO‑8601 representation and the converter must stay untouched
        assertEquals(zdt.toString(), result);
        // In newer Mockito versions the method is verifyNoInteractions (verifyZeroInteractions was removed)
        verifyNoInteractions(mockConverter);

        // -----------------------------------------------------------------
        // Additional scenario – null input should yield null without touching the converter
        // Act
        String nullResult = ZonedDateTimeConversions.toString(null, mockConverter);

        // Assert
        assertNull(nullResult);
        // No new interactions should have happened
        verifyNoMoreInteractions(mockConverter);
    }
}

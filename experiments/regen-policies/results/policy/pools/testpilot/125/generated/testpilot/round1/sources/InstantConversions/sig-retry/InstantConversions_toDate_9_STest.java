package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Date;
import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toDate(Object, Converter)}.
 */
public class InstantConversions_toDate_9_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1. When the source object is already a java.util.Date the
        //    method must return it unchanged and must not invoke the
        //    supplied Converter.
        // ------------------------------------------------------------
        Date alreadyDate = new Date();
        // Converter is a raw type – it does not have generic parameters.
        Converter mockConverter = mock(Converter.class);

        Date resultFromDate = InstantConversions.toDate(alreadyDate, mockConverter);
        assertSame("When the source is a Date the same instance should be returned", alreadyDate, resultFromDate);
        // No interaction with the converter is expected.
        verifyZeroInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2. When the source object is NOT a Date the method must delegate
        //    to the Converter, passing the source object and Date.class,
        //    and return whatever the Converter supplies.
        // ------------------------------------------------------------
        String isoString = "2023-01-01T00:00:00Z";
        Date expectedConverted = Date.from(Instant.parse(isoString));

        // Configure the mock to return the expected Date for the given input.
        when(mockConverter.convert(isoString, Date.class)).thenReturn(expectedConverted);

        Date resultFromString = InstantConversions.toDate(isoString, mockConverter);
        assertEquals("The Date returned by the converter should be propagated", expectedConverted, resultFromString);
        // Verify that the converter was called exactly once with the correct arguments.
        verify(mockConverter, times(1)).convert(isoString, Date.class);
        // No further interactions.
        verifyNoMoreInteractions(mockConverter);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.Date;
import java.time.Instant;

public class InstantConversions_toDate_9_SBTest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1) Direct numeric conversion – the Converter must NOT be used.
        // ------------------------------------------------------------
        Converter mockConverter = mock(Converter.class);
        Long numericInput = 123_456_789L;

        Date resultFromNumber = InstantConversions.toDate(numericInput, mockConverter);
        assertNotNull("Resulting Date should not be null", resultFromNumber);
        assertEquals("Date should be created from the numeric value",
                numericInput.longValue(), resultFromNumber.getTime());

        // verify that the mock converter was never invoked for a plain Number
        verifyNoInteractions(mockConverter);

        // ------------------------------------------------------------
        // 2) Non‑numeric input – the Converter must be consulted.
        // ------------------------------------------------------------
        String stringInput = "987654321";
        long expectedMillis = 987_654_321L;
        Instant expectedInstant = Instant.ofEpochMilli(expectedMillis);

        // configure the mock to return the expected Instant when asked to convert the string
        when(mockConverter.convert(eq(stringInput), eq(Instant.class))).thenReturn(expectedInstant);

        Date resultFromString = InstantConversions.toDate(stringInput, mockConverter);
        assertNotNull("Resulting Date should not be null", resultFromString);
        assertEquals("Date should be created from the value supplied by the Converter",
                expectedMillis, resultFromString.getTime());

        // verify that the converter was called exactly once with the expected arguments
        verify(mockConverter, times(1)).convert(eq(stringInput), eq(Instant.class));
        // no other interactions should have happened
        verifyNoMoreInteractions(mockConverter);
    }
}

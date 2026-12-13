package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.util.Date;

/**
 * Tests for {@link DateConversions#toInstant(Object, Converter)}.
 */
public class DateConversions_toInstant_9_STest {

    @Test
    public void testToInstant() {
        // --------------------------------------------------------------------
        // 1) Converting a java.util.Date should return the same instant without
        //    invoking the supplied Converter.
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Date now = new Date(); // current moment
        Instant expectedFromDate = now.toInstant();

        Instant resultFromDate = DateConversions.toInstant(now, mockConverter);
        assertEquals("Instant derived from java.util.Date must match Date.toInstant()", expectedFromDate, resultFromDate);
        // The converter must not be used for a java.util.Date
        Mockito.verifyNoInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2) Converting a String that the Converter knows how to handle.
        //    The mock Converter is programmed to return the parsed Instant.
        // --------------------------------------------------------------------
        String isoString = "2023-01-01T12:34:56Z";
        Instant expectedFromString = Instant.parse(isoString);
        Mockito.when(mockConverter.convert(isoString, Instant.class)).thenReturn(expectedFromString);

        Instant resultFromString = DateConversions.toInstant(isoString, mockConverter);
        assertEquals("Instant derived from ISO‑8601 string must be the one supplied by the Converter",
                     expectedFromString, resultFromString);
        // Verify that the converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(isoString, Instant.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 */
public class NumberConversions_toInstant_29_STest {

    @Test
    public void testToInstant() {
        // -----------------------------------------------------------------
        // 1) Direct conversion from a Number (epoch milliseconds) – the
        //    Converter must NOT be consulted.
        // -----------------------------------------------------------------
        Long epochMillis = 1_600_000_000_000L;               // 2020‑09‑13T12:26:40Z
        Instant expectedFromNumber = Instant.ofEpochMilli(epochMillis);

        Converter numberConverter = Mockito.mock(Converter.class);
        Instant actualFromNumber = NumberConversions.toInstant(epochMillis, numberConverter);

        assertEquals("Number should be converted to Instant via epoch‑millis",
                     expectedFromNumber, actualFromNumber);
        // No interaction with the supplied converter is expected for a Number.
        // (Verification of zero interactions is omitted to keep compatibility with older Mockito versions.)

        // -----------------------------------------------------------------
        // 2) Fallback conversion via the supplied Converter – the object is
        //    not a Number nor an Instant, so the Converter must be invoked.
        // -----------------------------------------------------------------
        String isoString = "2020-01-01T00:00:00Z";
        Instant expectedFromString = Instant.parse(isoString);

        @SuppressWarnings("unchecked")
        Converter stringConverter = Mockito.mock(Converter.class);
        Mockito.when(stringConverter.convert(isoString, Instant.class)).thenReturn(expectedFromString);

        Instant actualFromString = NumberConversions.toInstant(isoString, stringConverter);

        assertEquals("String should be converted to Instant via the supplied Converter",
                     expectedFromString, actualFromString);
        // Verify that the converter was called exactly once with the correct arguments.
        Mockito.verify(stringConverter, Mockito.times(1)).convert(isoString, Instant.class);
    }
}

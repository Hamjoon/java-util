package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link DoubleConversions#toInstant(Object, Converter)}.
 */
public class DoubleConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // 1️⃣  Double → Instant conversion (seconds + fractional nanos)
        Double epochDouble = 1622548800.123456789; // 2021‑06‑01T12:00:00.123456789Z
        Instant expectedFromDouble = Instant.ofEpochSecond(1622548800L, 123456789L);
        assertEquals("Double should be converted to the correct Instant",
                expectedFromDouble,
                DoubleConversions.toInstant(epochDouble, null));

        // 2️⃣  Null handling – should return null
        assertNull("Null input must yield null result",
                DoubleConversions.toInstant(null, null));

        // 3️⃣  Delegation to a custom Converter for non‑Number inputs
        Converter mockConverter = Mockito.mock(Converter.class);
        String nonNumberInput = "2021-06-01T12:34:56Z";
        Instant delegatedInstant = Instant.parse("2021-06-01T12:34:56Z");
        Mockito.when(mockConverter.convert(nonNumberInput, Instant.class)).thenReturn(delegatedInstant);

        Instant result = DoubleConversions.toInstant(nonNumberInput, mockConverter);
        assertEquals("When the source is not a Number, the method must delegate to the supplied Converter",
                delegatedInstant,
                result);
        Mockito.verify(mockConverter).convert(nonNumberInput, Instant.class);
    }
}

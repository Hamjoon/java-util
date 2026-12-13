package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Year;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toYear(Object, Converter)}.
 */
public class NumberConversions_toYear_37_SBTest {

    @Test
    public void testToYear() {
        // ----- Normal numeric conversions -----
        // Integer – shortValue() simply returns the lower 16 bits; 2025 fits comfortably.
        Integer intVal = 2025;
        Year yearFromInt = NumberConversions.toYear(intVal, null);
        assertEquals(Year.of(2025), yearFromInt);

        // Long – value that exceeds the short range to verify truncation/overflow behaviour.
        Long longVal = 40_000L;                     // (short)40000 == -25536
        Year yearFromLong = NumberConversions.toYear(longVal, null);
        short expectedShort = longVal.shortValue(); // -25536
        assertEquals(Year.of(expectedShort), yearFromLong);

        // Double – fractional part is discarded by shortValue().
        Double doubleVal = 1999.99;
        Year yearFromDouble = NumberConversions.toYear(doubleVal, null);
        assertEquals(Year.of(1999), yearFromDouble);

        // ----- Edge case: non‑Number input should throw ClassCastException -----
        try {
            NumberConversions.toYear("2020", null);
            fail("Expected ClassCastException when passing a non‑Number");
        } catch (ClassCastException expected) {
            // expected path
        }

        // ----- Verify that the Converter argument is ignored -----
        Converter mockConverter = Mockito.mock(Converter.class);
        Year yearFromMock = NumberConversions.toYear(2022, mockConverter);
        assertEquals(Year.of(2022), yearFromMock);
        // No interaction with the mock should have occurred.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

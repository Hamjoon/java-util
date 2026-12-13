package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toShort(Object, Converter)}.
 */
public class MapConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // a mock Converter – the implementation of toShort does not use it directly,
        // but the method signature requires a non‑null argument for some code paths.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Direct Short instance – should be returned unchanged.
        Short fromShort = 7;
        Short resultShort = MapConversions.toShort(fromShort, mockConverter);
        assertEquals("Short value should be unchanged", fromShort, resultShort);

        // 2. Integer – should be converted to Short (truncating if necessary).
        Integer fromInt = 12345;
        Short expectedFromInt = fromInt.shortValue();
        Short resultInt = MapConversions.toShort(fromInt, mockConverter);
        assertEquals("Integer should be converted to Short", expectedFromInt, resultInt);

        // 3. String containing a numeric value – should be parsed to Short.
        String fromString = "321";
        Short expectedFromString = Short.valueOf(fromString);
        Short resultString = MapConversions.toShort(fromString, mockConverter);
        assertEquals("String numeric value should be parsed to Short", expectedFromString, resultString);

        // 4. Null input – should return null rather than throwing NPE.
        Short resultNull = MapConversions.toShort(null, mockConverter);
        assertNull("Null input should produce null output", resultNull);
    }
}

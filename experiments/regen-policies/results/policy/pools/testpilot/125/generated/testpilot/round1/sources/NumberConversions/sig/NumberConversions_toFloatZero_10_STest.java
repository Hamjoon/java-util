package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toFloatZero(Object, Converter)}.
 */
public class NumberConversions_toFloatZero_10_STest {

    // Simple dummy class used to trigger the Converter path.
    private static class Dummy {}

    @Test
    public void testToFloatZero() {
        // 1. null input should return 0.0f
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero(null, null));

        // 2. Integer input should be converted to its float value
        assertEquals(Float.valueOf(42f), NumberConversions.toFloatZero(Integer.valueOf(42), null));

        // 3. String that represents a valid float should be parsed
        assertEquals(Float.valueOf(3.14f), NumberConversions.toFloatZero("3.14", null));

        // 4. String that does NOT represent a number should return 0.0f
        assertEquals(Float.valueOf(0f), NumberConversions.toFloatZero("not-a-number", null));

        // 5. Non‑numeric object – the supplied Converter should be used
        Converter mockConverter = Mockito.mock(Converter.class);
        Dummy dummy = new Dummy();
        Mockito.when(mockConverter.convert(dummy, Float.class)).thenReturn(5.5f);

        assertEquals(Float.valueOf(5.5f), NumberConversions.toFloatZero(dummy, mockConverter));

        // Verify that the converter was invoked exactly once for the dummy object
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Float.class);
    }
}

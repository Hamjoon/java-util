package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toFloat(Object, Converter)}.
 */
public class MapConversions_toFloat_6_STest {

    @Test
    public void testToFloat() {
        // Create a mock Converter that will be used only for non‑numeric, non‑String inputs.
        Converter mock = Mockito.mock(Converter.class);

        // 1. Verify that a numeric input is converted directly without delegating to the Converter.
        Float intResult = MapConversions.toFloat(Integer.valueOf(5), mock);
        assertEquals(5.0f, intResult, 0.00001f);
        // No conversion should have been requested from the mock.
        Mockito.verify(mock, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // Reset the mock to clear previous interactions.
        Mockito.reset(mock);

        // 2. Verify that a String that looks like a number is also converted directly.
        //    The implementation should parse the String itself, not call the Converter.
        Float strResult = MapConversions.toFloat("123.45", mock);
        assertEquals(123.45f, strResult, 0.00001f);
        // Still no interaction with the mock.
        Mockito.verify(mock, Mockito.never()).convert(Mockito.any(), Mockito.any());

        // Reset again for the next scenario.
        Mockito.reset(mock);

        // 3. Verify that an arbitrary object is delegated to the Converter.
        Object customObj = new Object();
        Mockito.when(mock.convert(Mockito.eq(customObj), Mockito.eq(Float.class))).thenReturn(9.87f);
        Float customResult = MapConversions.toFloat(customObj, mock);
        assertEquals(9.87f, customResult, 0.00001f);
        // Ensure the Converter was called exactly once with the expected arguments.
        Mockito.verify(mock, Mockito.times(1)).convert(Mockito.eq(customObj), Mockito.eq(Float.class));

        // 4. Verify that a null source returns null (no conversion attempted).
        assertNull(MapConversions.toFloat(null, mock));
    }
}

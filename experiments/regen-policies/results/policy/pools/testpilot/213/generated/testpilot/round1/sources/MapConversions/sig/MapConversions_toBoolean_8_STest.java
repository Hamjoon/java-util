package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toBoolean(Object, Converter)}.
 */
public class MapConversions_toBoolean_8_STest {

    @Test
    public void testToBoolean() {
        // 1. Null input should return null
        assertNull(MapConversions.toBoolean(null, Mockito.mock(Converter.class)));

        // 2. Direct Boolean values are returned unchanged
        assertTrue(MapConversions.toBoolean(Boolean.TRUE, Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean(Boolean.FALSE, Mockito.mock(Converter.class)));

        // 3. Numeric values: zero → false, non‑zero → true
        assertFalse(MapConversions.toBoolean(Integer.valueOf(0), Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean(Integer.valueOf(42), Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean(Long.valueOf(0L), Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean(Long.valueOf(-7L), Mockito.mock(Converter.class)));

        // 4. String values: common true/false literals
        assertTrue(MapConversions.toBoolean("true", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("false", Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean("YES", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("no", Mockito.mock(Converter.class)));
        assertTrue(MapConversions.toBoolean("1", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("0", Mockito.mock(Converter.class)));
        // numeric strings other than 0 should be true
        assertTrue(MapConversions.toBoolean("123", Mockito.mock(Converter.class)));
        // whitespace should be trimmed
        assertTrue(MapConversions.toBoolean("  true  ", Mockito.mock(Converter.class)));
        assertFalse(MapConversions.toBoolean("\tfalse\n", Mockito.mock(Converter.class)));

        // 5. Fallback to the supplied Converter for an unsupported type
        class Dummy {}
        Dummy dummy = new Dummy();

        Converter mockConverter = Mockito.mock(Converter.class);
        // stub the converter to return Boolean.TRUE for the dummy instance
        Mockito.when(mockConverter.convert(dummy, Boolean.class)).thenReturn(Boolean.TRUE);

        Boolean result = MapConversions.toBoolean(dummy, mockConverter);
        assertTrue("Fallback conversion should return the value supplied by the mock Converter", result);
        // verify that the converter was indeed invoked with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dummy, Boolean.class);
    }
}

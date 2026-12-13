package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toShort(Object, Converter)}.
 */
public class MapConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Use a real Converter to guarantee the internal conversion map is initialized.
        Converter realConverter = new Converter();

        // 1. Null source should return null (converter is irrelevant)
        assertNull("Null source must produce null",
                MapConversions.toShort(null, realConverter));

        // 2. Numeric source (Integer) should be converted via shortValue()
        Short fromInt = MapConversions.toShort(Integer.valueOf(123), realConverter);
        assertEquals("Integer 123 should become Short 123",
                Short.valueOf((short) 123), fromInt);

        // 3. String source that represents a number should be parsed
        Short fromString = MapConversions.toShort("45", realConverter);
        assertEquals("String \"45\" should become Short 45",
                Short.valueOf((short) 45), fromString);

        // 4. Non‑numeric, non‑Number source should be delegated to the supplied Converter
        Object customObject = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(customObject, Short.class))
               .thenReturn(Short.valueOf((short) 7));

        Short fromCustom = MapConversions.toShort(customObject, mockConverter);
        assertEquals("Custom object should be converted via the mock Converter",
                Short.valueOf((short) 7), fromCustom);
        Mockito.verify(mockConverter).convert(customObject, Short.class);
    }
}

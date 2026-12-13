package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class MapConversions_toShort_3_STest {

    @Test
    public void testToShort() {
        // Create a mock Converter – it will only be used for types that MapConversions cannot handle directly.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Direct numeric conversion (Integer → Short)
        assertEquals(Short.valueOf((short) 10), MapConversions.toShort(10, converter));

        // 2. String numeric conversion ("20" → Short)
        assertEquals(Short.valueOf((short) 20), MapConversions.toShort("20", converter));

        // 3. Null input should yield null (no conversion attempted)
        assertNull(MapConversions.toShort(null, converter));

        // 4. Delegation to the supplied Converter for an unsupported type
        Object custom = new Object();
        Mockito.when(converter.convert(custom, Short.class)).thenReturn(Short.valueOf((short) 30));

        Short result = MapConversions.toShort(custom, converter);
        assertEquals(Short.valueOf((short) 30), result);

        // Verify that the mock Converter was indeed invoked for the custom object.
        Mockito.verify(converter).convert(custom, Short.class);
    }
}

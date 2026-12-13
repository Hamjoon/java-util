package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tests for {@link MapConversions#toUUID(Object, Converter)}.
 */
public class MapConversions_toUUID_1_SBTest {

    @Test
    public void testToUUID() {
        // Arrange – create a map that contains the required keys
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.MOST_SIG_BITS, "123");   // values can be any Object; we use String for simplicity
        map.put(MapConversions.LEAST_SIG_BITS, "456");

        // Mock a Converter that will turn the above String values into long primitives
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert("123", long.class)).thenReturn(123L);
        Mockito.when(converter.convert("456", long.class)).thenReturn(456L);

        // Act – invoke the method under test
        Object result = MapConversions.toUUID(map, converter);

        // Assert – the result must be a UUID built from the converted long values
        assertTrue("Result should be a UUID", result instanceof UUID);
        UUID uuid = (UUID) result;
        assertEquals("Most significant bits mismatch", 123L, uuid.getMostSignificantBits());
        assertEquals("Least significant bits mismatch", 456L, uuid.getLeastSignificantBits());

        // Verify that the converter was called exactly twice with the expected arguments
        Mockito.verify(converter, Mockito.times(1)).convert("123", long.class);
        Mockito.verify(converter, Mockito.times(1)).convert("456", long.class);
        Mockito.verifyNoMoreInteractions(converter);
    }
}

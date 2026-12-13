package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toShort(Object, Converter)}.
 */
public class MapConversions_toShort_3_SBTest {

    @Test
    public void testToShort() {
        // ----- Scenario 1: direct Short instance (no conversion needed) -----
        Short direct = 42;
        // Use a real Converter instance (the library's default) – it should simply return the same Short.
        Converter realConverter = new Converter(new ConverterOptions());
        Short resultDirect = MapConversions.toShort(direct, realConverter);
        assertEquals("Direct Short should be returned unchanged", direct, resultDirect);

        // ----- Scenario 2: Map containing a numeric value that must be converted -----
        CompactLinkedMap map = new CompactLinkedMap();
        map.put("value", Integer.valueOf(123)); // map holds an Integer

        // Mock a Converter so we can verify that it is invoked correctly.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the mock is asked to convert the Integer 123 to Short, return the expected Short.
        Mockito.when(mockConverter.convert(Integer.valueOf(123), Short.class))
               .thenReturn(Short.valueOf((short) 123));

        Short resultFromMap = MapConversions.toShort(map, mockConverter);
        assertEquals("Map value should be converted to Short via the Converter",
                     Short.valueOf((short) 123), resultFromMap);

        // Verify that the mock Converter was called exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Integer.valueOf(123), Short.class);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_STest {

    @Test
    public void testToString() {
        // Arrange – a deterministic map (LinkedHashMap preserves insertion order)
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Mock a Converter that simply returns the object's toString()
        @SuppressWarnings("unchecked")
        Converter<String> converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? null : arg.toString();
               });

        // Act – invoke the method under test
        String result = MapConversions.toString(map, converter);

        // Assert – the result should be the same as the standard Map.toString()
        assertEquals("{a=1, b=2}", result);

        // Verify that the converter was used for each key and each value
        Mockito.verify(converter).convert("a", String.class);
        Mockito.verify(converter).convert("b", String.class);
        Mockito.verify(converter).convert(1, String.class);
        Mockito.verify(converter).convert(2, String.class);
        // No more interactions
        Mockito.verifyNoMoreInteractions(converter);
    }
}

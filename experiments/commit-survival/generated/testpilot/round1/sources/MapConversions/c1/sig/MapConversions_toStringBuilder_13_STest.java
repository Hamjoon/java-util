package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toStringBuilder(Object, Converter)}.
 */
public class MapConversions_toStringBuilder_13_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange – create a map with a known insertion order
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("alpha", 123);
        map.put("beta", "xyz");
        map.put("gamma", true);

        // Mock a Converter that simply returns the object's toString() when asked for a String
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test
        StringBuilder sb = MapConversions.toStringBuilder(map, mockConverter);

        // Assert – the StringBuilder should contain the map in the expected format
        // CompactLinkedMap preserves insertion order, so we expect:
        // {alpha=123, beta=xyz, gamma=true}
        String expected = "{alpha=123, beta=xyz, gamma=true}";
        assertNotNull("Resulting StringBuilder must not be null", sb);
        assertEquals("StringBuilder content does not match expected map representation",
                     expected, sb.toString());

        // Verify that the converter was called for each map entry value
        Mockito.verify(mockConverter, Mockito.times(3))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}

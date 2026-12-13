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
        CompactLinkedMap<String, Object> innerMap = new CompactLinkedMap<>();
        innerMap.put("alpha", 123);
        innerMap.put("beta", "xyz");
        innerMap.put("gamma", true);

        // The MapConversions.toStringBuilder method expects the incoming map to contain
        // a special key ("value" or "_v") whose associated value is the object to be
        // converted to a StringBuilder.  Wrap the map accordingly.
        CompactLinkedMap<String, Object> wrapper = new CompactLinkedMap<>();
        wrapper.put("value", innerMap);   // required key for conversion

        // Mock a Converter that simply returns the object's toString() when asked for a String
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object arg = invocation.getArgument(0);
                   return arg == null ? "null" : arg.toString();
               });

        // Act – invoke the method under test
        StringBuilder sb = MapConversions.toStringBuilder(wrapper, mockConverter);

        // Assert – the StringBuilder should contain the map in the expected format
        // CompactLinkedMap preserves insertion order, so we expect:
        // {alpha=123, beta=xyz, gamma=true}
        String expected = "{alpha=123, beta=xyz, gamma=true}";
        assertNotNull("Resulting StringBuilder must not be null", sb);
        assertEquals("StringBuilder content does not match expected map representation",
                     expected, sb.toString());

        // Verify that the converter was called exactly once for the wrapped value
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}

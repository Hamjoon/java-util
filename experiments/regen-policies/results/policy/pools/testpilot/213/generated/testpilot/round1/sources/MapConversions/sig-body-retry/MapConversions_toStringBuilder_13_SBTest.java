package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code MapConversions.toStringBuilder(Object, Converter)} method.
 * The test verifies that a simple {@link java.util.Map} wrapped in the required
 * {@code value} key is converted to a {@link StringBuilder} whose textual
 * representation contains the expected key‑value pairs.
 */
public class MapConversions_toStringBuilder_13_SBTest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a simple map with two entries
        Map<String, Object> inner = new HashMap<>();
        inner.put("a", 1);
        inner.put("b", "text");

        // The MapConversions implementation expects the map to contain a
        // special key ("value" or "_v") that holds the actual map to be
        // rendered as a StringBuilder.
        Map<String, Object> wrapper = new HashMap<>();
        wrapper.put("value", inner);   // could also be "_v"

        // A Converter mock that simply returns the supplied value unchanged.
        @SuppressWarnings("unchecked")
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act – invoke the method under test
        StringBuilder sb = MapConversions.toStringBuilder(wrapper, converter);
        assertNotNull("Resulting StringBuilder must not be null", sb);
        String result = sb.toString();

        // Assert – the resulting string must contain both key/value pairs.
        // The exact formatting (braces, commas, spaces) is implementation‑dependent,
        // so we only check for the presence of the expected fragments.
        assertThat("Result should contain key a with value 1",
                result, Matchers.containsString("a=1"));
        assertThat("Result should contain key b with value text",
                result, Matchers.containsString("b=text"));
    }
}

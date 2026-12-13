package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toStringBuilder(Object, Converter)}.
 */
public class MapConversions_toStringBuilder_13_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange – create a simple map with deterministic ordering (LinkedHashMap would guarantee order,
        // but HashMap is sufficient for the containsString checks we perform).
        Map<String, Integer> map = new HashMap<>();
        map.put("a", 1);
        map.put("b", 2);

        // Mock a Converter that converts any value to a String prefixed with "converted:".
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   return "converted:" + from;
               });

        // Act – invoke the method under test.
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert – the result must not be null and must contain the expected fragments.
        assertNotNull("StringBuilder should not be null", sb);
        String result = sb.toString();

        // The exact ordering of entries is not guaranteed for a HashMap, so we only assert that
        // each key/value pair appears somewhere in the output.
        assertThat(result, allOf(
                startsWith("{"),
                endsWith("}"),
                containsString("a"),
                containsString("b"),
                containsString("converted:1"),
                containsString("converted:2")
        ));

        // Verify that the converter was called exactly twice – once for each map value.
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}

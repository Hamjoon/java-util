package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.LinkedHashMap;

/**
 * Tests for {@link MapConversions#toString(Object, Converter)}.
 */
public class MapConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange – a deterministic map (LinkedHashMap preserves insertion order)
        LinkedHashMap<String, Integer> map = new LinkedHashMap<>();
        map.put("first", 1);
        map.put("second", 2);

        // Mock a Converter that simply prefixes the argument with "X-"
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> "X-" + invocation.getArgument(0));

        // Act – invoke the method under test
        String result = MapConversions.toString(map, converter);

        // Assert – the converter must have been called exactly once per key
        Mockito.verify(converter, Mockito.times(2))
               .convert(Mockito.any(), Mockito.eq(String.class));
        Mockito.verify(converter).convert("first", String.class);
        Mockito.verify(converter).convert("second", String.class);

        // The resulting string must contain the converted keys in order,
        // separated by a comma (the exact delimiter is implementation‑defined,
        // so we only check for presence of a comma).
        assertNotNull(result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString("X-first"),
                Matchers.containsString("X-second")
        ));
        assertTrue("Result should contain a comma separating entries", result.contains(","));
    }
}

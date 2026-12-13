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
 *
 * The {@code MapConversions.toString} implementation requires the source map to contain a
 * special key – either {@code "value"} or {@code "_v"} – whose associated value will be
 * converted to a {@link String}.  The original test supplied a map without such a key,
 * causing an {@code IllegalArgumentException}.  This fixed test supplies the required
 * key and verifies that the supplied {@link Converter} is invoked exactly once for the
 * value associated with that key.
 */
public class MapConversions_toString_11_SBTest {

    @Test
    public void testToString() {
        // Arrange – a deterministic map containing the required key ("value")
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("value", "first");          // the value that will be converted
        map.put("ignored", 123);            // extra entry that should be ignored by the method

        // Mock a Converter that simply prefixes the argument with "X-"
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> "X-" + invocation.getArgument(0));

        // Act – invoke the method under test
        String result = MapConversions.toString(map, converter);

        // Assert – the converter must have been called exactly once for the "value" entry
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.eq("first"), Mockito.eq(String.class));

        // The resulting string must be the converted value
        assertNotNull(result);
        assertEquals("X-first", result);
    }
}

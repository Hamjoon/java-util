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
 *
 * The {@code MapConversions.toStringBuilder} method expects a {@link Map} that contains a
 * special key – either {@code "value"} or {@code "_v"} – whose associated value will be
 * converted to a {@link StringBuilder}. The original test supplied a regular map of
 * entries, which caused an {@code IllegalArgumentException}. This fixed test supplies a
 * correctly‑structured map and verifies the conversion behaviour.
 */
public class MapConversions_toStringBuilder_13_STest {

    @Test
    public void testToStringBuilderWithValueKey() {
        // Arrange – a map that satisfies the contract of toStringBuilder().
        Map<String, Object> map = new HashMap<>();
        map.put("value", "hello world");

        // Mock a Converter that converts any value to a String prefixed with "converted:".
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   return "converted:" + from;
               });

        // Act – invoke the method under test.
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert – the result must not be null and must contain the converted value.
        assertNotNull("StringBuilder should not be null", sb);
        String result = sb.toString();

        assertThat(result, allOf(
                startsWith("converted:"),          // the converter prefix
                containsString("hello world")    // original content
        ));

        // Verify that the converter was called exactly once – for the "value" entry.
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }

    @Test
    public void testToStringBuilderWithUnderscoreVKey() {
        // Arrange – using the alternative key "_v".
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "another test");

        // Re‑use the same mock behaviour.
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(String.class)))
               .thenAnswer(invocation -> {
                   Object from = invocation.getArgument(0);
                   return "converted:" + from;
               });

        // Act.
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert.
        assertNotNull(sb);
        String result = sb.toString();

        assertThat(result, allOf(
                startsWith("converted:"),
                containsString("another test")
        ));

        // Verify a single conversion call.
        Mockito.verify(converter, Mockito.times(1))
               .convert(Mockito.any(), Mockito.eq(String.class));
    }
}

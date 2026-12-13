package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class MapConversions_toStringBuilder_13_STest {

    @Test
    public void testToStringBuilder() {
        // Arrange – a deterministic map with predictable iteration order
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("a", 1);
        map.put("b", "text");

        // Mock a Converter that simply returns a StringBuilder containing the object's toString()
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.eq("a"), Mockito.eq(StringBuilder.class)))
               .thenReturn(new StringBuilder("a"));
        Mockito.when(converter.convert(Mockito.eq("b"), Mockito.eq(StringBuilder.class)))
               .thenReturn(new StringBuilder("b"));
        Mockito.when(converter.convert(Mockito.eq(1), Mockito.eq(StringBuilder.class)))
               .thenReturn(new StringBuilder("1"));
        Mockito.when(converter.convert(Mockito.eq("text"), Mockito.eq(StringBuilder.class)))
               .thenReturn(new StringBuilder("text"));

        // Act
        StringBuilder sb = MapConversions.toStringBuilder(map, converter);

        // Assert – the builder is not null and contains the expected representation
        assertNotNull("Resulting StringBuilder should not be null", sb);
        String result = sb.toString();

        // Expected format: {a=1, b=text}
        assertThat("StringBuilder content should match map representation",
                result,
                Matchers.allOf(
                        Matchers.startsWith("{"),
                        Matchers.endsWith("}"),
                        Matchers.containsString("a=1"),
                        Matchers.containsString("b=text")
                ));

        // Verify that the converter was invoked for each key and each value
        Mockito.verify(converter).convert("a", StringBuilder.class);
        Mockito.verify(converter).convert("b", StringBuilder.class);
        Mockito.verify(converter).convert(1, StringBuilder.class);
        Mockito.verify(converter).convert("text", StringBuilder.class);
    }
}

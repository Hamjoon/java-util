package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_30_STest {

    @Test
    public void testToClass() {
        // Arrange – a mock Converter (not used for the String case but required by the signature)
        Converter mockConverter = Mockito.mock(Converter.class);
        // The mock should simply return null for any conversion request; the method under test
        // does not rely on the converter when the input is already a Class or a String.
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.any())).thenReturn(null);

        // 1. When the input is already a Class, the same Class should be returned.
        Class<?> resultFromClass = MapConversions.toClass(String.class, mockConverter);
        assertThat("When passing a Class, the same Class should be returned", resultFromClass, sameInstance(String.class));

        // 2. When the input is a fully‑qualified class name, the method should resolve it.
        Class<?> resultFromString = MapConversions.toClass("java.lang.Integer", mockConverter);
        assertThat("String class name should be resolved to the corresponding Class object",
                resultFromString, sameInstance(Integer.class));

        // 3. When the input is a map containing a 'class' entry, the method should use the
        //    converter to resolve the class name.  We simulate this by configuring the mock
        //    converter to return the expected Class when it receives the map value.
        java.util.Map<String, Object> map = new java.util.HashMap<>();
        map.put("class", "java.lang.Boolean");

        // Configure the mock to return Boolean.class when asked to convert the map's "class" value.
        Mockito.when(mockConverter.convert("java.lang.Boolean", Class.class)).thenReturn(Boolean.class);

        Class<?> resultFromMap = MapConversions.toClass(map, mockConverter);
        assertThat("Map with a 'class' entry should be converted to the corresponding Class",
                resultFromMap, sameInstance(Boolean.class));

        // Verify that the converter was invoked exactly once for the map case.
        Mockito.verify(mockConverter, Mockito.times(1)).convert("java.lang.Boolean", Class.class);
    }
}

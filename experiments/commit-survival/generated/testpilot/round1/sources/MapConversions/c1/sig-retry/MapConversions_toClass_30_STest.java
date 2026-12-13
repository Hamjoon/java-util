package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 */
public class MapConversions_toClass_30_STest {

    @Test
    public void testToClass() {
        // Arrange – a mock Converter that knows how to turn a String class name into a Class object
        Converter mockConverter = Mockito.mock(Converter.class);
        String className = "java.lang.Integer";
        Mockito.when(mockConverter.convert(className, Class.class)).thenReturn(Integer.class);

        // The MapConversions.toClass method expects a Map with a "class" entry,
        // not a raw String.  Build that map here.
        Map<String, Object> map = new HashMap<>();
        map.put("class", className);

        // Act – invoke the method under test
        Class<?> result = MapConversions.toClass(map, mockConverter);

        // Assert – the returned Class should be Integer.class and the converter must have been called once
        assertEquals("The conversion should yield Integer.class", Integer.class, result);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(className, Class.class);
    }
}

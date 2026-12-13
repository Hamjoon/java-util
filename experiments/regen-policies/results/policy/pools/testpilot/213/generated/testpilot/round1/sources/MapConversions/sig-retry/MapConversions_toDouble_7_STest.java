package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toDouble(Object, Converter)}.
 *
 * The original test failed because {@code MapConversions.toDouble} casts the
 * supplied object to {@link java.util.Map} before any type checks. Supplying a
 * plain {@link Double}, {@link Integer} or {@link String} therefore caused a
 * {@code ClassCastException}. The fixed test now always supplies a {@code Map}
 * that contains the value under the key {@code "value"}, which matches the
 * expected input format for the method.
 */
public class MapConversions_toDouble_7_STest {

    private static final String KEY = "value";

    @Test
    public void testToDouble_WithDirectDoubleInMap() {
        Double d = 5.5;
        Map<String, Object> map = new HashMap<>();
        map.put(KEY, d);
        assertEquals(d, MapConversions.toDouble(map, null));
    }

    @Test
    public void testToDouble_WithIntegerInMap() {
        Integer i = 10;
        Map<String, Object> map = new HashMap<>();
        map.put(KEY, i);
        assertEquals(Double.valueOf(10.0), MapConversions.toDouble(map, null));
    }

    @Test
    public void testToDouble_WithNumericStringInMap() {
        String numericString = "3.14";
        Map<String, Object> map = new HashMap<>();
        map.put(KEY, numericString);
        assertEquals(Double.valueOf(3.14), MapConversions.toDouble(map, null));
    }

    @Test
    public void testToDouble_WithNonNumericStringInMap() {
        String badString = "not a number";
        Map<String, Object> map = new HashMap<>();
        map.put(KEY, badString);
        assertNull(MapConversions.toDouble(map, null));
    }

    @Test
    public void testToDouble_WithNullInput() {
        assertNull(MapConversions.toDouble(null, null));
    }

    @Test
    public void testToDouble_WithUnknownTypeAndConverter() {
        class Foo { }
        Foo foo = new Foo();

        Map<String, Object> map = new HashMap<>();
        map.put(KEY, foo);

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(foo), Mockito.eq(Double.class)))
               .thenReturn(42.0);

        assertEquals(Double.valueOf(42.0), MapConversions.toDouble(map, mockConverter));

        // Verify that the mock was indeed called once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(foo), Mockito.eq(Double.class));
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.sameInstance;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link MapConversions#toClass(Object, Converter)}.
 *
 * The current implementation of {@code MapConversions.toClass(Object, Converter)} expects the
 * first argument to be a {@link Map} that contains a {@code "class"} entry.  It does **not**
 * handle a raw {@link Class} or a {@link String} directly – those cases would result in a
 * {@code ClassCastException}.  This test therefore focuses on the supported map‑based usage.
 */
public class MapConversions_toClass_30_STest {

    @Test
    public void testToClassFromMap() {
        // Arrange – a mock Converter that will be asked to convert the value of the "class" entry.
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert the string "java.lang.Boolean" to a Class,
        // it should return Boolean.class.
        Mockito.when(mockConverter.convert(eq("java.lang.Boolean"), eq(Class.class)))
               .thenReturn(Boolean.class);

        // Build the map that mimics the structure expected by MapConversions.toClass.
        Map<String, Object> map = new HashMap<>();
        map.put("class", "java.lang.Boolean");

        // Act – invoke the method under test.
        Class<?> result = MapConversions.toClass(map, mockConverter);

        // Assert – the returned Class should be Boolean.class.
        assertThat("Map with a 'class' entry should be converted to the corresponding Class",
                result, sameInstance(Boolean.class));

        // Verify that the converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(eq("java.lang.Boolean"), eq(Class.class));
    }

    @Test
    public void testToClassWithNullMapReturnsNull() {
        // Arrange – a mock Converter (won't be used because the input is null).
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – pass a null reference.
        Class<?> result = MapConversions.toClass(null, mockConverter);

        // Assert – the method should simply return null.
        assertThat("Passing null should result in null", result, org.hamcrest.CoreMatchers.nullValue());

        // No interaction with the converter should have occurred.
        Mockito.verifyNoInteractions(mockConverter);
    }
}

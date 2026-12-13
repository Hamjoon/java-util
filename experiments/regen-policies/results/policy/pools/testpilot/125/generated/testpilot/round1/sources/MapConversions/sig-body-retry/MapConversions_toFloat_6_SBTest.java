package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link MapConversions#toFloat(Object, Converter)}.
 *
 * The {@code MapConversions.toFloat(..)} method expects the source object to be a {@link Map}
 * that contains a key named {@code "value"} whose associated value is either a {@link Float}
 * already or a value that must be converted by the supplied {@link Converter}.
 *
 * The original test passed a plain {@link Float} and a {@link String} directly to the method,
 * which caused a {@code ClassCastException} because the implementation casts the source to a
 * {@code Map}.  The fixed test now supplies a proper map and verifies both the direct‑return
 * path (when the map already holds a {@code Float}) and the conversion path (when the map
 * holds a {@code String} that must be converted via a mocked {@code Converter}).
 */
public class MapConversions_toFloat_6_SBTest {

    /**
     * When the map already contains a {@link Float} under the key {@code "value"} the method
     * should return that {@code Float} unchanged and must not invoke the {@link Converter}.
     */
    @Test
    public void testToFloat_ReturnsExistingFloat() {
        // arrange
        Map<String, Object> source = new HashMap<>();
        Float expected = 5.5f;
        source.put("value", expected);

        // act
        Float actual = MapConversions.toFloat(source, null);

        // assert
        assertEquals("The Float stored in the map should be returned unchanged",
                expected, actual);
    }

    /**
     * When the map contains a {@link String} under the key {@code "value"} the supplied
     * {@link Converter} must be used to perform the conversion.  The test verifies that the
     * converter is called exactly once with the correct arguments and that its result is
     * returned.
     */
    @Test
    public void testToFloat_UsesConverterForString() {
        // arrange
        Map<String, Object> source = new HashMap<>();
        String stringValue = "3.14";
        source.put("value", stringValue);

        @SuppressWarnings("unchecked")
        Converter<Float> mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(stringValue, Float.class)).thenReturn(3.14f);

        // act
        Float actual = MapConversions.toFloat(source, mockConverter);

        // assert
        assertEquals("Converted String should yield the expected Float",
                3.14f, actual, 0.00001f);

        // verify that the converter was invoked exactly once with the expected parameters
        Mockito.verify(mockConverter, Mockito.times(1))
                .convert(stringValue, Float.class);
    }
}

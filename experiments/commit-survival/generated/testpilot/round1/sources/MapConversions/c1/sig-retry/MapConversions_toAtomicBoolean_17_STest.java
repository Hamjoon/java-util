package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toAtomicBoolean(Object, Converter)}.
 *
 * The {@code MapConversions.toAtomicBoolean} method expects its source argument to be a {@link Map}
 * (or {@code null}).  The original test passed raw values (e.g., {@code Boolean}, {@code String},
 * {@code Integer}) which caused a {@code ClassCastException} because the implementation casts the
 * source to {@code Map}.  This fixed test wraps each value in a {@code Map} with the key
 * {@code "value"} – the key used by the conversion logic – and verifies the expected behaviour.
 */
public class MapConversions_toAtomicBoolean_17_STest {

    private static Map<String, Object> mapWith(Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put("value", value);
        return m;
    }

    @Test
    public void testToAtomicBoolean_directBooleanValues() {
        // 1. Direct Boolean values wrapped in a map
        AtomicBoolean abTrue = MapConversions.toAtomicBoolean(mapWith(Boolean.TRUE), null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = MapConversions.toAtomicBoolean(mapWith(Boolean.FALSE), null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());
    }

    @Test
    public void testToAtomicBoolean_stringRepresentations() {
        // 2. String representations (case‑insensitive) wrapped in a map
        AtomicBoolean abStrTrue = MapConversions.toAtomicBoolean(mapWith("true"), null);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        AtomicBoolean abStrFalse = MapConversions.toAtomicBoolean(mapWith("FALSE"), null);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());
    }

    @Test
    public void testToAtomicBoolean_numericValues() {
        // 3. Numeric values – non‑zero is true, zero is false, wrapped in a map
        AtomicBoolean abIntOne = MapConversions.toAtomicBoolean(mapWith(Integer.valueOf(1)), null);
        assertNotNull(abIntOne);
        assertTrue(abIntOne.get());

        AtomicBoolean abIntZero = MapConversions.toAtomicBoolean(mapWith(Integer.valueOf(0)), null);
        assertNotNull(abIntZero);
        assertFalse(abIntZero.get());
    }

    @Test
    public void testToAtomicBoolean_nullInput() {
        // 4. Null input should return null (no conversion performed)
        assertNull(MapConversions.toAtomicBoolean(null, null));
    }

    @Test
    public void testToAtomicBoolean_delegationToCustomConverter() {
        // 5. Delegation to a custom Converter for an unsupported type
        class Dummy {}
        Dummy dummy = new Dummy();

        // Mock a Converter that will be asked to convert the dummy object.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);

        // When the mock is asked to convert the dummy to AtomicBoolean, return the expected instance.
        Mockito.when(mockConverter.convert(dummy, AtomicBoolean.class)).thenReturn(expected);

        // The source map contains the dummy under the expected key.
        AtomicBoolean result = MapConversions.toAtomicBoolean(mapWith(dummy), mockConverter);

        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter).convert(dummy, AtomicBoolean.class);

        // The result should be exactly the instance supplied by the mock.
        assertSame(expected, result);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toAtomicBoolean(Object, Converter)}.
 */
public class MapConversions_toAtomicBoolean_17_STest {

    @Test
    public void testToAtomicBoolean() {
        // 1. Direct Boolean values
        AtomicBoolean abTrue = MapConversions.toAtomicBoolean(Boolean.TRUE, null);
        assertNotNull(abTrue);
        assertTrue(abTrue.get());

        AtomicBoolean abFalse = MapConversions.toAtomicBoolean(Boolean.FALSE, null);
        assertNotNull(abFalse);
        assertFalse(abFalse.get());

        // 2. String representations (case‑insensitive)
        AtomicBoolean abStrTrue = MapConversions.toAtomicBoolean("true", null);
        assertNotNull(abStrTrue);
        assertTrue(abStrTrue.get());

        AtomicBoolean abStrFalse = MapConversions.toAtomicBoolean("FALSE", null);
        assertNotNull(abStrFalse);
        assertFalse(abStrFalse.get());

        // 3. Numeric values – non‑zero is true, zero is false
        AtomicBoolean abIntOne = MapConversions.toAtomicBoolean(Integer.valueOf(1), null);
        assertNotNull(abIntOne);
        assertTrue(abIntOne.get());

        AtomicBoolean abIntZero = MapConversions.toAtomicBoolean(Integer.valueOf(0), null);
        assertNotNull(abIntZero);
        assertFalse(abIntZero.get());

        // 4. Null input should return null (no conversion performed)
        assertNull(MapConversions.toAtomicBoolean(null, null));

        // 5. Delegation to a custom Converter for an unsupported type
        class Dummy {}
        Dummy dummy = new Dummy();

        // Mock a Converter that will be asked to convert the dummy object.
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        AtomicBoolean expected = new AtomicBoolean(true);
        // When the mock is asked to convert the dummy to AtomicBoolean, return the expected instance.
        Mockito.when(mockConverter.convert(dummy, AtomicBoolean.class)).thenReturn(expected);

        AtomicBoolean result = MapConversions.toAtomicBoolean(dummy, mockConverter);
        // Verify that the mock was indeed invoked.
        Mockito.verify(mockConverter).convert(dummy, AtomicBoolean.class);
        // The result should be exactly the instance supplied by the mock.
        assertSame(expected, result);
    }
}

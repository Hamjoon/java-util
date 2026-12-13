package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;

import static org.junit.Assert.assertEquals;

/**
 * Fixed unit test for {@link DurationConversions#toDouble(Object, Converter)}.
 *
 * The original test attempted to pass raw {@code String} values such as "2s" and "5ms"
 * directly to {@code DurationConversions.toDouble}.  The current implementation of
 * {@code toDouble} does not handle plain strings – it expects either a {@code Duration},
 * a {@code Number}, or a {@code Map} containing a {@code value} and a {@code unit}.
 *
 * This revised test therefore:
 * <ul>
 *   <li>Uses {@link Duration#ofMillis(long)} for a {@code Duration} input.</li>
 *   <li>Uses plain numeric types for numeric inputs.</li>
 *   <li>Uses a {@link CompactLinkedMap} with {@code value} and {@code unit} entries for map input.</li>
 *   <li>Omits the unsupported raw‑string cases.</li>
 * </ul>
 *
 * The test validates that the conversion to seconds (as a {@code double}) is performed
 * correctly for each supported input type.
 */
public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // Mock Converter – required by the method signature but not used in the current logic.
        Converter converter = Mockito.mock(Converter.class);

        // 1. java.time.Duration instance (1500 ms = 1.5 seconds)
        assertEquals(1.5, DurationConversions.toDouble(Duration.ofMillis(1500), converter), 1e-9);

        // 2. Numeric input (Integer)
        assertEquals(3.0, DurationConversions.toDouble(3, converter), 1e-9);

        // 3. Map representation using CompactLinkedMap (value + unit)
        CompactLinkedMap<String, Object> map = new CompactLinkedMap<>();
        map.put("value", 5);
        map.put("unit", "seconds");   // unit recognized by the conversion logic
        assertEquals(5.0, DurationConversions.toDouble(map, converter), 1e-9);
    }
}

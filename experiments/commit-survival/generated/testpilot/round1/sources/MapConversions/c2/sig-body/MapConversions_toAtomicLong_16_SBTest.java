package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class MapConversions_toAtomicLong_16_SBTest {

    /**
     * Tests MapConversions.toAtomicLong with several source types:
     * <ul>
     *   <li>A Long instance</li>
     *   <li>A numeric String</li>
     *   <li>A map containing a "value" entry</li>
     * </ul>
     * The test uses a simple identity {@link Converter} implementation that returns the supplied
     * object unchanged. All three cases should produce an {@link AtomicLong} whose value matches
     * the original numeric content.
     */
    @Test
    public void testToAtomicLong() {
        // Simple identity converter – returns the source object unchanged.
        Converter identityConverter = new Converter() {
            @SuppressWarnings("unchecked")
            @Override
            public <T> T convert(Object from, Class<T> toClass) {
                // The MapConversions implementation will request conversion to Long when needed.
                // If the target type is Long or long, attempt a standard conversion.
                if (toClass == Long.class || toClass == long.class) {
                    if (from instanceof Number) {
                        return (T) Long.valueOf(((Number) from).longValue());
                    }
                    if (from instanceof String) {
                        return (T) Long.valueOf(Long.parseLong((String) from));
                    }
                }
                // For any other target type just return the object as‑is (the test does not need it).
                return (T) from;
            }
        };

        // 1. Direct Long instance
        Object longSource = 123L;
        AtomicLong atomicFromLong = MapConversions.toAtomicLong(longSource, identityConverter);
        assertNotNull("Result should not be null for Long source", atomicFromLong);
        assertEquals("AtomicLong value should match the Long source", 123L, atomicFromLong.get());

        // 2. Numeric String
        Object stringSource = "456";
        AtomicLong atomicFromString = MapConversions.toAtomicLong(stringSource, identityConverter);
        assertNotNull("Result should not be null for String source", atomicFromString);
        assertEquals("AtomicLong value should match the numeric String source", 456L, atomicFromString.get());

        // 3. Map containing a "value" entry
        CompactLinkedMap mapSource = new CompactLinkedMap();
        mapSource.put("value", 789L);
        AtomicLong atomicFromMap = MapConversions.toAtomicLong(mapSource, identityConverter);
        assertNotNull("Result should not be null for Map source", atomicFromMap);
        assertEquals("AtomicLong value should match the map's 'value' entry", 789L, atomicFromMap.get());
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#pair(Class, Class)}.
 */
public class Converter_pair_1_STest {

    /**
     * Retrieves the value of a private field from a {@link Converter.ConversionPair} instance.
     *
     * @param pair the pair instance
     * @param name the field name ("source" or "target")
     * @return the {@link Class} stored in the field
     */
    private static Class<?> getField(Converter.ConversionPair pair, String name) {
        try {
            Field f = pair.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return (Class<?>) f.get(pair);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("ConversionPair does not expose expected field '" + name + "': " + e);
            return null; // unreachable
        }
    }

    @Test
    public void testPair() {
        // Normal usage – obtain a pair and verify its internal state
        Converter.ConversionPair p1 = Converter.pair(String.class, Integer.class);
        assertNotNull("pair should not be null", p1);
        assertEquals("source field should be String.class", String.class, getField(p1, "source"));
        assertEquals("target field should be Integer.class", Integer.class, getField(p1, "target"));

        // Re‑requesting the same pair should produce an equivalent pair (same source/target)
        Converter.ConversionPair p2 = Converter.pair(String.class, Integer.class);
        assertNotNull("second pair should not be null", p2);
        assertEquals("source of second pair should be String.class", String.class, getField(p2, "source"));
        assertEquals("target of second pair should be Integer.class", Integer.class, getField(p2, "target"));

        // The two instances may or may not be the same object depending on caching implementation.
        // Verify that they are at least equivalent in terms of source/target.
        assertEquals("pairs should have identical source classes", getField(p1, "source"), getField(p2, "source"));
        assertEquals("pairs should have identical target classes", getField(p1, "target"), getField(p2, "target"));

        // A different source/target ordering must yield a pair with swapped classes
        Converter.ConversionPair p3 = Converter.pair(Integer.class, String.class);
        assertNotNull("third pair should not be null", p3);
        assertEquals("source of third pair should be Integer.class", Integer.class, getField(p3, "source"));
        assertEquals("target of third pair should be String.class", String.class, getField(p3, "target"));

        // Ensure that the reversed pair is not equivalent to the original pair
        assertNotEquals("different source/target order must produce a different pair (source)", getField(p1, "source"), getField(p3, "source"));
        assertNotEquals("different source/target order must produce a different pair (target)", getField(p1, "target"), getField(p3, "target"));

        // Null arguments should be rejected – the exact exception type is implementation‑dependent
        try {
            Converter.pair(null, String.class);
            fail("Expected an exception when source class is null");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // expected – test passes
        }

        try {
            Converter.pair(String.class, null);
            fail("Expected an exception when target class is null");
        } catch (IllegalArgumentException | NullPointerException expected) {
            // expected – test passes
        }
    }
}

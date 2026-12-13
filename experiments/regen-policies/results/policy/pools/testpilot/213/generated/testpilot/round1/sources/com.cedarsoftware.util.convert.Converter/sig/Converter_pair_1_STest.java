package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link Converter#pair(Class, Class)}.
 */
public class Converter_pair_1_STest {

    @Test
    public void testPair() {
        // Normal usage – obtain a pair and verify its internal state
        Converter.ConversionPair p1 = Converter.pair(String.class, Integer.class);
        assertNotNull("pair should not be null", p1);

        // The ConversionPair implementation stores the source and target classes in fields
        try {
            Field sourceField = p1.getClass().getDeclaredField("source");
            sourceField.setAccessible(true);
            Field targetField = p1.getClass().getDeclaredField("target");
            targetField.setAccessible(true);

            assertEquals("source field should be String.class", String.class, sourceField.get(p1));
            assertEquals("target field should be Integer.class", Integer.class, targetField.get(p1));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("ConversionPair does not expose expected fields: " + e);
        }

        // Re‑requesting the same pair should return the identical instance (caching)
        Converter.ConversionPair p2 = Converter.pair(String.class, Integer.class);
        assertSame("pair should be cached and return the same instance", p1, p2);

        // A different source/target ordering must yield a different instance
        Converter.ConversionPair p3 = Converter.pair(Integer.class, String.class);
        assertNotSame("different source/target order must produce a different pair", p1, p3);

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

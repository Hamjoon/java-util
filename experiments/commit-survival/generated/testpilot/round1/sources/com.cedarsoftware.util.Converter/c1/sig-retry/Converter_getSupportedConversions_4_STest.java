package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 *
 * The original test assumed that the map returned by {@code Converter.getSupportedConversions()}
 * used fully‑qualified class names as keys. In the current implementation the keys are the
 * simple class names (e.g. {@code "String"} instead of {@code "java.lang.String"}).  The test
 * has therefore been updated to locate the appropriate entries regardless of whether the
 * implementation uses simple or fully‑qualified names.
 */
public class Converter_getSupportedConversions_4_STest {

    /**
     * Helper that returns the target‑type set for a given source class name, handling both
     * simple and fully‑qualified keys.
     *
     * @param conversions the map returned by {@code Converter.getSupportedConversions()}
     * @param className   the fully‑qualified class name to look for (e.g. {@code "java.lang.String"})
     * @return the associated target set, or {@code null} if no entry matches
     */
    private static Set<String> findTargetSet(Map<String, Set<String>> conversions, String className) {
        // Direct match (fully‑qualified name)
        Set<String> set = conversions.get(className);
        if (set != null) {
            return set;
        }
        // Fallback to simple name (the part after the last dot)
        String simpleName = className.substring(className.lastIndexOf('.') + 1);
        return conversions.get(simpleName);
    }

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain entries", conversions.isEmpty());

        // Verify that String conversions are present and include a few well‑known targets
        Set<String> stringTargets = findTargetSet(conversions, "java.lang.String");
        assertNotNull("String source conversions should be present", stringTargets);
        assertTrue("String should be convertible to Integer",
                stringTargets.contains("java.lang.Integer") || stringTargets.contains("Integer"));
        assertTrue("String should be convertible to Boolean",
                stringTargets.contains("java.lang.Boolean") || stringTargets.contains("Boolean"));
        assertTrue("String should be convertible to java.math.BigDecimal",
                stringTargets.contains("java.math.BigDecimal") || stringTargets.contains("BigDecimal"));
        assertTrue("String should be convertible to java.util.Date",
                stringTargets.contains("java.util.Date") || stringTargets.contains("Date"));

        // Verify that Integer conversions are present and include String as a target
        Set<String> integerTargets = findTargetSet(conversions, "java.lang.Integer");
        assertNotNull("Integer source conversions should be present", integerTargets);
        assertTrue("Integer should be convertible to String",
                integerTargets.contains("java.lang.String") || integerTargets.contains("String"));
        assertTrue("Integer should be convertible to java.math.BigDecimal",
                integerTargets.contains("java.math.BigDecimal") || integerTargets.contains("BigDecimal"));

        // Verify that the returned map is immutable
        try {
            conversions.put("foo.Bar", Collections.emptySet());
            fail("The conversion map should be immutable and reject put operations");
        } catch (UnsupportedOperationException expected) {
            // expected – map is immutable
        }

        // Verify that the individual target sets are immutable
        try {
            stringTargets.add("foo.Bar");
            fail("The target set should be immutable and reject add operations");
        } catch (UnsupportedOperationException expected) {
            // expected – set is immutable
        }
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link Converter#getSupportedConversions()}.
 */
public class Converter_getSupportedConversions_4_STest {

    @Test
    public void testGetSupportedConversions() {
        // Obtain the map of supported conversions
        Map<String, Set<String>> conversions = Converter.getSupportedConversions();

        // Basic sanity checks
        assertNotNull("The conversion map must not be null", conversions);
        assertFalse("The conversion map must contain entries", conversions.isEmpty());

        // Verify that String conversions are present and include a few well‑known targets
        Set<String> stringTargets = conversions.get("java.lang.String");
        assertNotNull("String source conversions should be present", stringTargets);
        assertTrue("String should be convertible to Integer", stringTargets.contains("java.lang.Integer"));
        assertTrue("String should be convertible to Boolean", stringTargets.contains("java.lang.Boolean"));
        assertTrue("String should be convertible to java.math.BigDecimal", stringTargets.contains("java.math.BigDecimal"));
        assertTrue("String should be convertible to java.util.Date", stringTargets.contains("java.util.Date"));

        // Verify that Integer conversions are present and include String as a target
        Set<String> integerTargets = conversions.get("java.lang.Integer");
        assertNotNull("Integer source conversions should be present", integerTargets);
        assertTrue("Integer should be convertible to String", integerTargets.contains("java.lang.String"));
        assertTrue("Integer should be convertible to java.math.BigDecimal", integerTargets.contains("java.math.BigDecimal"));

        // Verify that the returned map is immutable
        try {
            conversions.put("foo.Bar", java.util.Collections.emptySet());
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

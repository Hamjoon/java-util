package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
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

        // The map itself must not be null
        assertNotNull("The conversions map should not be null", conversions);

        // It should contain a known source type, e.g., String
        assertTrue("Conversions should contain a key for String", conversions.containsKey("String"));
        Set<String> stringTargets = conversions.get("String");
        assertNotNull("Target set for String should not be null", stringTargets);

        // Verify that a few common target types are present for String
        assertThat("String should be convertible to common numeric and date types",
                stringTargets,
                Matchers.hasItems(
                        "Integer",
                        "Long",
                        "Double",
                        "Float",
                        "Boolean",
                        "BigDecimal",
                        "Date",
                        "LocalDate",
                        "LocalDateTime",
                        "String" // self‑conversion is usually present
                ));

        // Verify that primitive types are also represented
        assertTrue("Conversions should contain a key for int (primitive)", conversions.containsKey("int"));
        Set<String> intTargets = conversions.get("int");
        assertNotNull("Target set for int should not be null", intTargets);
        assertThat("int should be convertible to String", intTargets, Matchers.hasItem("String"));

        // The returned map should be immutable – attempts to modify it must fail
        try {
            conversions.put("FakeType", Collections.emptySet());
            fail("The conversions map should be immutable and reject put operations");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }

        // Likewise, the target sets themselves should be immutable
        try {
            stringTargets.add("FakeTarget");
            fail("The target set for a source type should be immutable");
        } catch (UnsupportedOperationException expected) {
            // Expected behaviour
        }
    }
}

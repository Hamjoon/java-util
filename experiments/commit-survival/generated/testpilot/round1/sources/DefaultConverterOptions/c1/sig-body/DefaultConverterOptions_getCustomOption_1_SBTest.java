package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DefaultConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultConverterOptions_getCustomOption_1_SBTest {

    @Test
    public void testGetCustomOption() {
        // Arrange: create a fresh options instance and populate it with custom values
        DefaultConverterOptions options = new DefaultConverterOptions();

        // The library provides a way to add custom options; if not, reflection could be used.
        // Here we assume the existence of a public setter method.
        options.setCustomOption("stringKey", "stringValue");
        options.setCustomOption("intKey", 123);
        options.setCustomOption("listKey", java.util.Arrays.asList("a", "b", "c"));

        // Act & Assert: retrieve each option using the generic getCustomOption method
        String retrievedString = options.getCustomOption("stringKey");
        assertEquals("stringValue", retrievedString);

        Integer retrievedInt = options.getCustomOption("intKey");
        assertEquals(Integer.valueOf(123), retrievedInt);

        @SuppressWarnings("unchecked")
        java.util.List<String> retrievedList = options.getCustomOption("listKey");
        assertEquals(java.util.Arrays.asList("a", "b", "c"), retrievedList);

        // Verify that a non‑existent key yields null rather than throwing an exception
        Object missing = options.getCustomOption("missingKey");
        assertNull(missing);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_addConversion_7_SBUTest {

    /** Simple target type used for the custom conversion test. */
    public static class Target {
        private final String value;

        public Target(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Target)) return false;
            Target target = (Target) o;
            return value != null ? value.equals(target.value) : target.value == null;
        }

        @Override
        public int hashCode() {
            return value != null ? value.hashCode() : 0;
        }

        @Override
        public String toString() {
            return "Target{" + "value='" + value + '\'' + '}';
        }
    }

    @Test
    public void testAddConversion() {
        // Define a conversion that appends "-converted" to the source string.
        Convert<String, Target> conversion = (from, conv) -> new Target(from + "-converted");

        // Register the conversion. The method should return the previous conversion (null here).
        Convert<?, ?> previous = Converter.addConversion(String.class, Target.class, conversion);
        assertNull("No previous conversion should exist for this pair", previous);

        // Verify that the returned Convert instance is the same one we supplied.
        Convert<?, ?> returned = Converter.addConversion(String.class, Target.class, conversion);
        assertSame("addConversion should return the conversion that was just added", conversion, returned);

        // Use the newly registered conversion via the static convert method.
        Target result = Converter.convert("testValue", Target.class);
        assertNotNull("Conversion result must not be null", result);
        assertEquals("Converted value does not match expected format",
                "testValue-converted", result.getValue());

        // Clean‑up: restore the original state by removing the custom conversion.
        // The Converter API does not expose a direct removal, but re‑adding a null conversion
        // (or a no‑op conversion) effectively overwrites the custom one for subsequent tests.
        Converter.addConversion(String.class, Target.class, (s, c) -> null);
    }
}

package com.cedarsoftware.util;

import com.cedarsoftware.util.Converter;
import com.cedarsoftware.util.convert.Convert;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converter_addConversion_7_SBDUTest {

    /** Simple target type used for the custom conversion tests. */
    public static class Dummy {
        private final String value;
        Dummy(String value) { this.value = value; }
        public String getValue() { return value; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Dummy)) return false;
            return value.equals(((Dummy) o).value);
        }
        @Override public int hashCode() { return value.hashCode(); }
        @Override public String toString() { return "Dummy[" + value + "]"; }
    }

    @Test
    public void testAddConversion() {
        // Create a fresh Converter instance to avoid interference from other tests.
        Converter converter = new Converter();

        // First conversion: String -> Dummy (stores the original string)
        Convert<Dummy> firstConversion = (from, conv) -> new Dummy((String) from);
        // Adding the conversion should return null because none existed before.
        Convert<?> previous = Converter.addConversion(String.class, Dummy.class, firstConversion);
        assertNull("First addition should return null (no previous conversion)", previous);

        // Verify that the newly added conversion is actually used.
        Dummy result = converter.convert("hello", Dummy.class);
        assertNotNull("Conversion result should not be null", result);
        assertEquals("Converted value should match the source string", "hello", result.getValue());

        // Second conversion: String -> Dummy (stores a constant different value)
        Convert<Dummy> secondConversion = (from, conv) -> new Dummy("overwritten");
        // Adding the same source/target pair should return the previous conversion.
        Convert<?> returnedPrevious = Converter.addConversion(String.class, Dummy.class, secondConversion);
        assertSame("Returned previous conversion should be the first conversion instance", firstConversion, returnedPrevious);

        // Verify that the new conversion now takes effect.
        Dummy overwrittenResult = converter.convert("any", Dummy.class);
        assertNotNull("Overwritten conversion result should not be null", overwrittenResult);
        assertEquals("Overwritten conversion should produce the constant value", "overwritten", overwrittenResult.getValue());
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBufferConversionsTest {

    /**
     * Helper class with a custom toString implementation.
     */
    private static class CustomObject {
        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Custom:" + value;
        }
    }

    /**
     * Verify that a plain String is returned unchanged.
     */
    @Test
    public void toString_WithString_ReturnsSameString() {
        String input = "Hello World";
        Converter converter = new Converter(new ConverterOptions()); // converter is ignored
        String result = StringBufferConversions.toString(input, converter);
        assertEquals("The method should return the original string", input, result);
    }

    /**
     * Verify that a StringBuilder's toString value is returned.
     */
    @Test
    public void toString_WithStringBuilder_ReturnsBuilderContent() {
        StringBuilder sb = new StringBuilder();
        sb.append("Builder ").append("Content");
        Converter converter = null; // null is acceptable because the method never touches it
        String result = StringBufferConversions.toString(sb, converter);
        assertEquals("The method should return the StringBuilder's toString()", sb.toString(), result);
    }

    /**
     * Verify that a custom object's overridden toString is used.
     */
    @Test
    public void toString_WithCustomObject_UsesCustomToString() {
        CustomObject obj = new CustomObject("TestValue");
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(obj, converter);
        assertEquals("Custom object's toString should be propagated", obj.toString(), result);
    }

    /**
     * Verify that the Converter argument is truly ignored.
     * The test passes a Converter that would normally convert numbers differently,
     * but the method simply calls Object.toString().
     */
    @Test
    public void toString_IgnoresConverterArgument() {
        Integer number = 42;
        // Create a Converter that, if used, could be configured to format numbers specially.
        // Here we just instantiate it; the method under test does not consult it.
        Converter converter = new Converter(new ConverterOptions());

        String result = StringBufferConversions.toString(number, converter);
        assertEquals("The result must be number's default toString()", "42", result);
    }

    /**
     * Verify that passing a null 'from' argument results in a NullPointerException,
     * because the implementation directly calls from.toString().
     */
    @Test(expected = NullPointerException.class)
    public void toString_NullFrom_ThrowsNullPointerException() {
        Converter converter = new Converter(new ConverterOptions());
        StringBufferConversions.toString(null, converter);
    }

    /**
     * Verify that a null Converter does not affect the outcome.
     */
    @Test
    public void toString_NullConverter_DoesNotAffectResult() {
        String input = "NoConverter";
        String result = StringBufferConversions.toString(input, null);
        assertEquals("Result should be unchanged when converter is null", input, result);
    }
}

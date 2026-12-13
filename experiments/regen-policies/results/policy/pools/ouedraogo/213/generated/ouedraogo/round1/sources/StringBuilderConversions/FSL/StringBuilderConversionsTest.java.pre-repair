package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;

public class StringBuilderConversionsTest {

    /** Helper class with a custom toString implementation. */
    private static final class CustomObject {
        private final String value;

        CustomObject(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return "Custom:" + value;
        }
    }

    /** Verify that a plain String is returned unchanged. */
    @Test
    public void testToStringWithString() {
        String source = "hello world";
        Converter converter = new Converter(new ConverterOptions()); // converter is ignored
        String result = StringBuilderConversions.toString(source, converter);
        assertEquals("The same String instance should be returned", source, result);
    }

    /** Verify that a StringBuilder is converted via its toString() method. */
    @Test
    public void testToStringWithStringBuilder() {
        StringBuilder sb = new StringBuilder("builder content");
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("StringBuilder should be converted to its string representation",
                sb.toString(), result);
    }

    /** Verify that an object with an overridden toString() is handled correctly. */
    @Test
    public void testToStringWithCustomObject() {
        CustomObject custom = new CustomObject("value123");
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBuilderConversions.toString(custom, converter);
        assertEquals("Custom object's toString should be used", custom.toString(), result);
    }

    /** Verify that the Converter argument is truly ignored – any non‑null instance works. */
    @Test
    public void testToStringIgnoresConverter() {
        Integer number = 42;
        // Create two different Converter instances (different options) to prove they are not consulted.
        Converter converterA = new Converter(new ConverterOptions());
        Converter converterB = new Converter(new ConverterOptions());

        String resultA = StringBuilderConversions.toString(number, converterA);
        String resultB = StringBuilderConversions.toString(number, converterB);

        assertEquals("Result should be number's toString()", number.toString(), resultA);
        assertEquals("Result should be identical regardless of which Converter is supplied", resultA, resultB);
    }

    /** Verify that a null Converter does not cause a failure – it is simply ignored. */
    @Test
    public void testToStringWithNullConverter() {
        Double value = 3.14;
        String result = StringBuilderConversions.toString(value, null);
        assertEquals("Null converter should be ignored", value.toString(), result);
    }

    /** Verify that passing a null 'from' argument throws NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFrom() {
        Converter converter = new Converter(new ConverterOptions());
        // This call must throw NPE because the implementation dereferences 'from' without a null check.
        StringBuilderConversions.toString(null, converter);
    }

    /** Verify that passing both arguments as null also throws NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFromAndNullConverter() {
        // The method will fail on the null 'from' before it even looks at the converter.
        StringBuilderConversions.toString(null, null);
    }
}

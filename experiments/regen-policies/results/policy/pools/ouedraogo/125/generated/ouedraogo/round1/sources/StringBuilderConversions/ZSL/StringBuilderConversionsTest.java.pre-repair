package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBuilderConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class StringBuilderConversionsTest {

    // Helper method to create a simple Converter instance (the converter is not used by the method under test)
    private Converter createConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToStringWithStringBuilder() {
        StringBuilder sb = new StringBuilder();
        sb.append("Hello");
        sb.append(' ');
        sb.append("World!");

        Converter converter = createConverter();

        String result = StringBuilderConversions.toString(sb, converter);
        assertEquals("Hello World!", result);
    }

    @Test
    public void testToStringWithWrapperTypes() {
        Converter converter = createConverter();

        Integer intObj = 42;
        Double doubleObj = 3.14159;
        Boolean boolObj = Boolean.TRUE;

        assertEquals("42", StringBuilderConversions.toString(intObj, converter));
        assertEquals("3.14159", StringBuilderConversions.toString(doubleObj, converter));
        assertEquals("true", StringBuilderConversions.toString(boolObj, converter));
    }

    @Test
    public void testToStringIgnoresConverterInstance() {
        // Provide a converter that would normally have custom behavior (if it were used)
        Converter converter = createConverter();

        // The method should simply delegate to from.toString(), ignoring the converter
        String custom = "IgnoredConverter";
        assertEquals(custom, StringBuilderConversions.toString(custom, converter));
    }

    @Test
    public void testToStringWithNullConverter() {
        // The converter argument is not used, so passing null must not affect the outcome
        String payload = "NoConverter";
        String result = StringBuilderConversions.toString(payload, null);
        assertEquals("NoConverter", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullObjectThrowsNPE() {
        // Passing a null 'from' should cause a NullPointerException when toString() is invoked
        Converter converter = createConverter();
        StringBuilderConversions.toString(null, converter);
    }

    @Test
    public void testToStringWithCustomObjectHavingOverriddenToString() {
        class Custom {
            private final String value;
            Custom(String value) { this.value = value; }
            @Override
            public String toString() {
                return "Custom:" + value;
            }
        }

        Custom custom = new Custom("xyz");
        Converter converter = createConverter();

        String result = StringBuilderConversions.toString(custom, converter);
        assertEquals("Custom:xyz", result);
    }
}

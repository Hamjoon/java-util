package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringBufferConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;

public class StringBufferConversionsTest {

    @Test
    public void testToStringWithInteger() {
        Integer value = 42;
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(value, converter);
        assertEquals("42", result);
    }

    @Test
    public void testToStringWithCustomObject() {
        class Custom {
            @Override
            public String toString() {
                return "customString";
            }
        }
        Custom custom = new Custom();
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(custom, converter);
        assertEquals("customString", result);
    }

    @Test
    public void testToStringIgnoresConverter() {
        StringBuilder sb = new StringBuilder("builder");
        // The converter is created but should not influence the result.
        Converter converter = new Converter(new ConverterOptions());
        String result = StringBufferConversions.toString(sb, converter);
        assertEquals(sb.toString(), result);
    }

    @Test
    public void testToStringWithNullConverter() {
        String data = "hello";
        // Passing null for the converter should still return the object's toString().
        String result = StringBufferConversions.toString(data, null);
        assertEquals("hello", result);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringWithNullFromThrowsNPE() {
        Converter converter = new Converter(new ConverterOptions());
        // This call is expected to throw NPE because 'from' is null.
        StringBufferConversions.toString(null, converter);
    }
}

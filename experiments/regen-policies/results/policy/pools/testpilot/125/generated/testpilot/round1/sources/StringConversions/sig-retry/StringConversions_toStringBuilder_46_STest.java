package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link StringConversions#toStringBuilder(Object, Converter)}.
 */
public class StringConversions_toStringBuilder_46_STest {

    // Simple POJO used for conversion testing
    private static class Dummy {
        private final int value;
        Dummy(int value) { this.value = value; }
        @Override public String toString() { return "Dummy" + value; }
    }

    @Test
    public void testToStringBuilder() {
        // 1. Null handling – should produce the literal "null"
        StringBuilder sbNull = StringConversions.toStringBuilder(null, null);
        assertEquals("null", sbNull.toString());

        // 2. Conversion of a custom object using a mocked Converter
        Dummy dummy = new Dummy(42);
        // Converter is not generic, so we mock the raw type
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert our Dummy to a String, return a known value
        Mockito.when(mockConverter.convert(Mockito.eq(dummy), Mockito.eq(String.class)))
               .thenReturn("converted");
        StringBuilder sbDummy = StringConversions.toStringBuilder(dummy, mockConverter);
        // The result should be exactly what the mock supplied
        assertEquals("converted", sbDummy.toString());
        // Verify that the converter was actually invoked
        Mockito.verify(mockConverter).convert(dummy, String.class);

        // 3. Array handling – ensure the format resembles a typical Java array string
        int[] numbers = {1, 2, 3};
        StringBuilder sbArray = StringConversions.toStringBuilder(numbers, null);
        // Expected pattern: [1, 2, 3] (allow optional spaces after commas)
        assertThat(sbArray.toString(), Matchers.matchesPattern("\\[1, ?2, ?3\\]"));
    }
}

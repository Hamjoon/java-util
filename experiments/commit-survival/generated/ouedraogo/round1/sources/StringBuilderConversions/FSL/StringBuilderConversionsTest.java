package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringBuilderConversionsTest {

    /** Simple POJO with overridden toString */
    private static final class Person {
        private final String name;
        Person(String name) { this.name = name; }
        @Override
        public String toString() {
            return "Person:" + name;
        }
    }

    /** POJO whose toString deliberately returns null (legal Java, though discouraged) */
    private static final class NullString {
        @Override
        public String toString() {
            return null;
        }
    }

    /** Helper to create a real Converter instance – the method under test does not use it. */
    private static Converter buildConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toStringReturnsObjectToString_ForStandardTypes() {
        Converter conv = buildConverter();

        assertEquals("123", StringBuilderConversions.toString(Integer.valueOf(123), conv));
        assertEquals("true", StringBuilderConversions.toString(Boolean.TRUE, conv));
        assertEquals("", StringBuilderConversions.toString("", conv));
        assertEquals("hello", StringBuilderConversions.toString("hello", conv));
    }

    @Test
    public void toStringReturnsObjectToString_ForStringBuilder() {
        Converter conv = buildConverter();

        StringBuilder sb = new StringBuilder();
        sb.append("builder");
        assertEquals("builder", StringBuilderConversions.toString(sb, conv));
    }

    @Test
    public void toStringReturnsObjectToString_ForCustomObject() {
        Converter conv = buildConverter();

        Person p = new Person("Alice");
        assertEquals("Person:Alice", StringBuilderConversions.toString(p, conv));
    }

    @Test
    public void toStringIgnoresConverterParameter() {
        // Pass a Converter that would normally be used for conversions – it should be ignored.
        Converter conv = buildConverter();

        String source = "ignore-me";
        assertEquals(source, StringBuilderConversions.toString(source, conv));

        // Also verify that a null Converter does not affect the outcome.
        assertEquals(source, StringBuilderConversions.toString(source, null));
    }

    @Test
    public void toStringReturnsNullWhenObjectToStringReturnsNull() {
        Converter conv = buildConverter();

        NullString ns = new NullString();
        assertNull("Method should return null when object's toString returns null",
                StringBuilderConversions.toString(ns, conv));
    }

    @Test(expected = NullPointerException.class)
    public void toStringThrowsNPE_WhenFromIsNull() {
        Converter conv = buildConverter();
        // The method directly dereferences 'from', so a NPE is expected.
        StringBuilderConversions.toString(null, conv);
    }

    @Test
    public void toStringWorksWithArrayObject() {
        Converter conv = buildConverter();

        int[] numbers = {1, 2, 3};
        // Arrays use Object.toString which yields a type‑name‑hashcode string.
        String expected = numbers.toString();
        assertEquals(expected, StringBuilderConversions.toString(numbers, conv));
    }

    @Test
    public void toStringConsistentlyMatchesDirectCall() {
        Converter conv = buildConverter();

        Object[] values = {
                "simple",
                new StringBuilder("sb"),
                Integer.valueOf(42),
                new Person("Bob"),
                new NullString()
        };

        for (Object v : values) {
            String direct = v.toString(); // may be null for NullString
            String viaMethod = StringBuilderConversions.toString(v, conv);
            assertThat("Result should match direct toString call for " + v.getClass().getSimpleName(),
                    viaMethod, is(direct));
        }
    }
}

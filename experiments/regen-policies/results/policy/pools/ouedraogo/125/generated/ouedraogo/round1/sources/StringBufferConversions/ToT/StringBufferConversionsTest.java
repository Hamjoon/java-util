package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StringBufferConversionsTest {

    /** Helper to create a default Converter instance. */
    private Converter defaultConverter() {
        // ConverterOptions has a public no‑arg constructor (as implied by the API).
        return new Converter(new ConverterOptions());
    }

    /** Simple POJO with a custom toString implementation. */
    private static class Person {
        private final String name;
        private final int age;

        Person(String name, int age) {
            this.name = name;
            this.age = age;
        }

        @Override
        public String toString() {
            return "Person{name='" + name + "', age=" + age + '}';
        }
    }

    /** POJO whose toString deliberately returns null – allowed by the language but unusual. */
    private static class NullString {
        @Override
        public String toString() {
            return null;
        }
    }

    /** 1. Typical use‑case: converting a non‑empty StringBuffer. */
    @Test
    public void toString_WithNonEmptyStringBuffer_ReturnsCorrectString() {
        StringBuffer sb = new StringBuffer("Hello, World!");
        String result = StringBufferConversions.toString(sb, defaultConverter());

        assertThat(result, is("Hello, World!"));
    }

    /** 2. Edge case: empty StringBuffer should yield an empty String, not null. */
    @Test
    public void toString_WithEmptyStringBuffer_ReturnsEmptyString() {
        StringBuffer sb = new StringBuffer();
        String result = StringBufferConversions.toString(sb, defaultConverter());

        assertThat(result, is(""));
    }

    /** 3. Verify that the Converter argument is completely ignored. */
    @Test
    public void toString_IgnoresConverterParameter_EvenWhenConverterIsNull() {
        StringBuffer sb = new StringBuffer("Ignored");
        // Pass null as the converter – the method should still work because it never touches the argument.
        String result = StringBufferConversions.toString(sb, null);

        assertThat(result, is("Ignored"));
    }

    /** 4. Custom object with its own toString – ensures delegation works for any Object. */
    @Test
    public void toString_WithCustomObject_DelegatesToObjectToString() {
        Person p = new Person("Alice", 30);
        String result = StringBufferConversions.toString(p, defaultConverter());

        assertThat(result, is("Person{name='Alice', age=30}"));
    }

    /** 5. Null source object should cause a NullPointerException, mirroring Object.toString() contract. */
    @Test(expected = NullPointerException.class)
    public void toString_WithNullSource_ThrowsNullPointerException() {
        StringBufferConversions.toString(null, defaultConverter());
    }

    /** 6. Source object's toString returns null – the method should propagate the null value. */
    @Test
    public void toString_WithObjectReturningNull_ReturnsNull() {
        NullString ns = new NullString();
        String result = StringBufferConversions.toString(ns, defaultConverter());

        assertNull(result);
    }

    /** 7. Very large StringBuffer – ensures no truncation or performance issues in the thin wrapper. */
    @Test
    public void toString_WithLargeStringBuffer_ReturnsFullString() {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            builder.append("x");
        }
        StringBuffer large = new StringBuffer(builder.toString());

        String result = StringBufferConversions.toString(large, defaultConverter());

        assertThat(result.length(), is(10_000));
        assertThat(result, containsString("xxxx")); // sanity check that content is as expected
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    /** Helper to create a simple Converter – the implementation is irrelevant for the static methods. */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toString_ShouldConvertFullArrayCorrectly() {
        Character[] input = new Character[]{'J', 'a', 'v', 'a'};
        String result = CharacterArrayConversions.toString(input, createConverter());

        assertThat(result, is("Java"));
        // Ensure a new String object is created (not the same reference as the input array's toString)
        assertNotSame(input, result);
    }

    @Test
    public void toString_ShouldHandleEmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, createConverter());

        assertThat(result, is(""));
        assertEquals(0, result.length());
    }

    @Test
    public void toString_ShouldTreatNullElementsAsStringLiteralNull() {
        Character[] input = new Character[]{'A', null, 'B'};
        String result = CharacterArrayConversions.toString(input, createConverter());

        // StringBuilder.append(null) yields the four‑character string "null"
        assertThat(result, is("AnullB"));
    }

    @Test(expected = NullPointerException.class)
    public void toString_ShouldThrowNPE_WhenInputIsNull() {
        CharacterArrayConversions.toString(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void toString_ShouldThrowClassCastException_WhenArrayIsNotCharacterArray() {
        // Passing a String[] forces the internal cast to fail
        Object notCharArray = new String[]{"x", "y"};
        CharacterArrayConversions.toString(notCharArray, createConverter());
    }

    @Test
    public void toStringBuilder_ShouldReturnEquivalentBuilder() {
        Character[] input = new Character[]{'T', 'e', 's', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, createConverter());

        assertThat(sb.toString(), is("Test"));
        // Verify that the builder's capacity is at least the length of the array (implementation detail)
        assertTrue(sb.capacity() >= input.length);
    }

    @Test
    public void toStringBuilder_ShouldHandleNullElements() {
        Character[] input = new Character[]{null, 'X'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, createConverter());

        // Null becomes "null"
        assertThat(sb.toString(), is("nullX"));
    }

    @Test
    public void toStringBuffer_ShouldReturnEquivalentBuffer() {
        Character[] input = new Character[]{'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, createConverter());

        assertThat(buffer.toString(), is("Buffer"));
        // Verify that the buffer's capacity respects the constructor argument
        assertTrue(buffer.capacity() >= input.length);
    }

    @Test
    public void toStringBuffer_ShouldHandleEmptyArray() {
        Character[] input = new Character[0];
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, createConverter());

        assertThat(buffer.length(), is(0));
        assertThat(buffer.toString(), is(""));
    }

    @Test
    public void allMethods_ShouldReturnIndependentObjects() {
        Character[] input = new Character[]{'X'};

        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, createConverter());
        StringBuffer sbuf = CharacterArrayConversions.toStringBuffer(input, createConverter());

        // The returned objects must be distinct instances
        assertNotSame(sb, sbuf);
        // Mutating one must not affect the other
        sb.append("Y");
        sbuf.append("Z");

        assertThat(sb.toString(), is("XY"));
        assertThat(sbuf.toString(), is("XZ"));
    }
}

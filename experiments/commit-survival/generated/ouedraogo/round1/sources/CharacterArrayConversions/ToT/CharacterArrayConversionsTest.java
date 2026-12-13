package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    /**
     * Helper method to create a simple Converter instance.
     */
    private Converter createConverter() {
        // Converter requires a ConverterOptions instance; use the default constructor.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToString_WithTypicalCharacters() {
        Character[] source = new Character[] { 'J', 'u', 'n', 'i', 't' };
        Converter converter = createConverter();

        String result = CharacterArrayConversions.toString(source, converter);

        assertThat("Result should be the concatenated characters", result, is("JUnit"));
        // Ensure the returned object is a new String (not the same reference as any input)
        assertNotSame("Result should not be the same reference as source array", source, result);
    }

    @Test
    public void testToString_WithEmptyArray() {
        Character[] source = new Character[0];
        Converter converter = createConverter();

        String result = CharacterArrayConversions.toString(source, converter);

        assertThat("Empty array should produce empty string", result, is(""));
        assertEquals("Length of result should be zero", 0, result.length());
    }

    @Test(expected = NullPointerException.class)
    public void testToString_WithNullArray() {
        Character[] source = null;
        Converter converter = createConverter();

        // This should throw NullPointerException when trying to access chars.length
        CharacterArrayConversions.toString(source, converter);
    }

    @Test
    public void testToString_WithNullElements() {
        Character[] source = new Character[] { 'A', null, 'C' };
        Converter converter = createConverter();

        String result = CharacterArrayConversions.toString(source, converter);

        // StringBuilder appends "null" for a null element
        assertThat(result, is("AnullC"));
    }

    @Test
    public void testToStringBuilder_WithTypicalCharacters() {
        Character[] source = new Character[] { 'B', 'e', 's', 't' };
        Converter converter = createConverter();

        StringBuilder sb = CharacterArrayConversions.toStringBuilder(source, converter);

        assertNotNull("StringBuilder should not be null", sb);
        assertThat(sb.toString(), is("Best"));
        assertEquals("Capacity should be at least the array length", source.length, sb.capacity());
    }

    @Test
    public void testToStringBuilder_WithEmptyArray() {
        Character[] source = new Character[0];
        Converter converter = createConverter();

        StringBuilder sb = CharacterArrayConversions.toStringBuilder(source, converter);

        assertNotNull(sb);
        assertThat(sb.toString(), is(""));
        assertEquals(0, sb.length());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilder_WithNullArray() {
        Character[] source = null;
        Converter converter = createConverter();

        CharacterArrayConversions.toStringBuilder(source, converter);
    }

    @Test
    public void testToStringBuilder_WithNullElements() {
        Character[] source = new Character[] { null, 'X' };
        Converter converter = createConverter();

        StringBuilder sb = CharacterArrayConversions.toStringBuilder(source, converter);

        // Null element is converted to the string "null"
        assertThat(sb.toString(), is("nullX"));
    }

    @Test
    public void testToStringBuffer_WithTypicalCharacters() {
        Character[] source = new Character[] { 'J', 'a', 'v', 'a' };
        Converter converter = createConverter();

        StringBuffer sbuf = CharacterArrayConversions.toStringBuffer(source, converter);

        assertNotNull(sbuf);
        assertThat(sbuf.toString(), is("Java"));
        assertEquals("Capacity should be at least the array length", source.length, sbuf.capacity());
    }

    @Test
    public void testToStringBuffer_WithEmptyArray() {
        Character[] source = new Character[0];
        Converter converter = createConverter();

        StringBuffer sbuf = CharacterArrayConversions.toStringBuffer(source, converter);

        assertNotNull(sbuf);
        assertThat(sbuf.toString(), is(""));
        assertEquals(0, sbuf.length());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuffer_WithNullArray() {
        Character[] source = null;
        Converter converter = createConverter();

        CharacterArrayConversions.toStringBuffer(source, converter);
    }

    @Test
    public void testToStringBuffer_WithNullElements() {
        Character[] source = new Character[] { 'Y', null, 'Z' };
        Converter converter = createConverter();

        StringBuffer sbuf = CharacterArrayConversions.toStringBuffer(source, converter);

        // Null element yields "null" string
        assertThat(sbuf.toString(), is("YnullZ"));
    }

    @Test
    public void testMethods_DoNotDependOnConverter() {
        // The Converter argument is not used inside the conversion methods.
        Character[] source = new Character[] { 'D', 'e', 'p', 'e', 'n', 'd' };
        Converter converter = null; // deliberately passing null

        // All methods should still work because they never touch the converter.
        assertThat(CharacterArrayConversions.toString(source, converter), is("Depend"));
        assertThat(CharacterArrayConversions.toStringBuilder(source, converter).toString(),
                is("Depend"));
        assertThat(CharacterArrayConversions.toStringBuffer(source, converter).toString(),
                is("Depend"));
    }
}

package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import org.hamcrest.MatcherAssert;

/**
 * Test suite for {@link CharacterArrayConversions}.
 *
 * The class under test provides three static conversion methods that
 * turn a {@code Character[]} into a {@code String}, {@code StringBuilder}
 * or {@code StringBuffer}.  The {@code Converter} argument is ignored,
 * but we still pass a value (including {@code null}) to verify that the
 * implementation does not depend on it.
 *
 * The tests are organized as follows:
 * <ul>
 *   <li>Extraction of public (package‑private) method signatures.</li>
 *   <li>Basic functionality tests for each conversion method.</li>
 *   <li>Edge‑case tests covering:
 *       <ul>
 *         <li>empty arrays</li>
 *         <li>null input array (expect {@link NullPointerException})</li>
 *         <li>arrays containing {@code null} elements</li>
 *         <li>arrays with Unicode characters</li>
 *         <li>very large arrays</li>
 *         <li>invalid source type (expect {@link ClassCastException})</li>
 *       </ul>
 *   </li>
 * </ul>
 *
 * All tests are written with JUnit 4.
 */
public class CharacterArrayConversionsTest {

    /* ----------------------------------------------------------------------
     *  Extracted method signatures (package‑private static methods)
     * ---------------------------------------------------------------------- */
    // static String toString(Object from, Converter converter)
    // static StringBuilder toStringBuilder(Object from, Converter converter)
    // static StringBuffer toStringBuffer(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     *  Helper to create a dummy Converter instance (the implementation does
     *  not use it, but we provide a non‑null instance for completeness).
     * ---------------------------------------------------------------------- */
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; we can use the default constructor.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringBasic() {
        Character[] input = new Character[] {'J', 'a', 'v', 'a'};
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("Java", result);
    }

    @Test
    public void testToStringBuilderBasic() {
        Character[] input = new Character[] {'J', 'U', 'N', 'I', 'T'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("JUNIT", sb.toString());
        // also verify that the builder capacity is at least the array length
        assertTrue(sb.capacity() >= input.length);
    }

    @Test
    public void testToStringBufferBasic() {
        Character[] input = new Character[] {'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("Buffer", buf.toString());
        // capacity check analogous to StringBuilder
        assertTrue(buf.capacity() >= input.length);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToStringEmptyArray() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("", result);
    }

    @Test
    public void testToStringBuilderEmptyArray() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("", sb.toString());
        assertEquals(0, sb.length());
    }

    @Test
    public void testToStringBufferEmptyArray() {
        Character[] input = new Character[0];
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("", buf.toString());
        assertEquals(0, buf.length());
    }

    @Test
    public void testToStringWithNullElements() {
        Character[] input = new Character[] {'A', null, 'C'};
        // StringBuilder.append(Object) will turn null into the string "null"
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("AnullC", result);
    }

    @Test
    public void testToStringBuilderWithNullElements() {
        Character[] input = new Character[] {null, 'X'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("nullX", sb.toString());
    }

    @Test
    public void testToStringBufferWithNullElements() {
        Character[] input = new Character[] {'Y', null};
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("Ynull", buf.toString());
    }

    @Test
    public void testToStringUnicodeCharacters() {
        Character[] input = new Character[] {'\u00E9', '\u20AC', '\uD83D', '\uDE00'}; // é, €, 😀 (surrogate pair)
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals("\u00E9\u20AC\uD83D\uDE00", result);
    }

    @Test
    public void testToStringBuilderUnicodeCharacters() {
        Character[] input = new Character[] {'\u03A9', '\u03C0'}; // Ω, π
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals("\u03A9\u03C0", sb.toString());
    }

    @Test
    public void testToStringBufferUnicodeCharacters() {
        Character[] input = new Character[] {'\u2603'}; // ☃
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals("\u2603", buf.toString());
    }

    @Test
    public void testToStringLargeArray() {
        int size = 10_000;
        Character[] input = new Character[size];
        StringBuilder expected = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            char ch = (char) ('a' + (i % 26));
            input[i] = ch;
            expected.append(ch);
        }
        String result = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals(expected.toString(), result);
    }

    @Test
    public void testToStringBuilderLargeArray() {
        int size = 15_000;
        Character[] input = new Character[size];
        StringBuilder expected = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            char ch = (char) ('0' + (i % 10));
            input[i] = ch;
            expected.append(ch);
        }
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter());
        assertEquals(expected.toString(), sb.toString());
    }

    @Test
    public void testToStringBufferLargeArray() {
        int size = 20_000;
        Character[] input = new Character[size];
        StringBuilder expected = new StringBuilder(size);
        for (int i = 0; i < size; i++) {
            char ch = (char) (i % 128);
            input[i] = ch;
            expected.append(ch);
        }
        StringBuffer buf = CharacterArrayConversions.toStringBuffer(input, dummyConverter());
        assertEquals(expected.toString(), buf.toString());
    }

    /* ----------------------------------------------------------------------
     *  Exception handling tests
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToStringNullArrayThrowsNPE() {
        CharacterArrayConversions.toString(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBuilderNullArrayThrowsNPE() {
        CharacterArrayConversions.toStringBuilder(null, dummyConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToStringBufferNullArrayThrowsNPE() {
        CharacterArrayConversions.toStringBuffer(null, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringInvalidSourceType() {
        // Pass an Object that is NOT a Character[]
        Object notAnArray = new int[] {1, 2, 3};
        CharacterArrayConversions.toString(notAnArray, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBuilderInvalidSourceType() {
        Object notAnArray = "not an array";
        CharacterArrayConversions.toStringBuilder(notAnArray, dummyConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToStringBufferInvalidSourceType() {
        Object notAnArray = new Object();
        CharacterArrayConversions.toStringBuffer(notAnArray, dummyConverter());
    }

    /* ----------------------------------------------------------------------
     *  Verify that the Converter argument is truly ignored.
     * ---------------------------------------------------------------------- */

    @Test
    public void testConverterArgumentIgnored() {
        Character[] input = new Character[] {'I', 'g', 'n', 'o', 'r', 'e'};
        // Pass a null converter – should behave exactly the same as a real one.
        String resultWithNull = CharacterArrayConversions.toString(input, null);
        String resultWithDummy = CharacterArrayConversions.toString(input, dummyConverter());
        assertEquals(resultWithDummy, resultWithNull);
    }
}

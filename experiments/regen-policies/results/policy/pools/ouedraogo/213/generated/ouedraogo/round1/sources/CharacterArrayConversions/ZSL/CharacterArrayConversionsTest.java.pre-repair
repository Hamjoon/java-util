package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CharacterArrayConversionsTest {

    private final Converter dummyConverter = new Converter(new ConverterOptions());

    @Test
    public void toString_convertsTypicalArray() {
        Character[] input = new Character[]{'J', 'a', 'v', 'a'};
        String result = CharacterArrayConversions.toString(input, dummyConverter);
        assertEquals("Java", result);
    }

    @Test
    public void toString_convertsEmptyArrayToEmptyString() {
        Character[] input = new Character[0];
        String result = CharacterArrayConversions.toString(input, dummyConverter);
        assertEquals("", result);
    }

    @Test
    public void toString_handlesUnicodeCharacters() {
        Character[] input = new Character[]{'\u00A9', '\u20AC', '\uD83D', '\uDE00'}; // ©, €, 😀 surrogate pair split
        // The surrogate pair will be treated as two separate characters, resulting in a string of four code units.
        String result = CharacterArrayConversions.toString(input, dummyConverter);
        assertEquals("\u00A9\u20AC\uD83D\uDE00", result);
    }

    @Test(expected = NullPointerException.class)
    public void toString_throwsNPEWhenArrayContainsNullElement() {
        Character[] input = new Character[]{'A', null, 'Z'};
        // The method does not guard against null elements; it should throw NPE when trying to append null.
        CharacterArrayConversions.toString(input, dummyConverter);
    }

    @Test(expected = NullPointerException.class)
    public void toString_throwsNPEWhenArrayIsNull() {
        CharacterArrayConversions.toString(null, dummyConverter);
    }

    @Test(expected = ClassCastException.class)
    public void toString_throwsClassCastExceptionWhenInputIsNotCharacterArray() {
        // Passing an incompatible type should result in a ClassCastException at the cast site.
        CharacterArrayConversions.toString("not an array", dummyConverter);
    }

    @Test
    public void toStringBuilder_returnsBuilderWithSameContent() {
        Character[] input = new Character[]{'T', 'e', 's', 't'};
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter);
        assertThat(sb, instanceOf(StringBuilder.class));
        assertEquals("Test", sb.toString());
    }

    @Test
    public void toStringBuilder_emptyArrayProducesEmptyBuilder() {
        Character[] input = new Character[0];
        StringBuilder sb = CharacterArrayConversions.toStringBuilder(input, dummyConverter);
        assertEquals(0, sb.length());
        assertEquals("", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuilder_throwsNPEWhenArrayContainsNull() {
        Character[] input = new Character[]{'X', null};
        CharacterArrayConversions.toStringBuilder(input, dummyConverter);
    }

    @Test
    public void toStringBuffer_returnsBufferWithSameContent() {
        Character[] input = new Character[]{'B', 'u', 'f', 'f', 'e', 'r'};
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, dummyConverter);
        assertThat(buffer, instanceOf(StringBuffer.class));
        assertEquals("Buffer", buffer.toString());
    }

    @Test
    public void toStringBuffer_emptyArrayProducesEmptyBuffer() {
        Character[] input = new Character[0];
        StringBuffer buffer = CharacterArrayConversions.toStringBuffer(input, dummyConverter);
        assertEquals(0, buffer.length());
        assertEquals("", buffer.toString());
    }

    @Test(expected = NullPointerException.class)
    public void toStringBuffer_throwsNPEWhenArrayContainsNull() {
        Character[] input = new Character[]{null};
        CharacterArrayConversions.toStringBuffer(input, dummyConverter);
    }

    // Additional sanity check: the converter argument is ignored, so passing a different (mocked) instance should not affect output.
    @Test
    public void methodsIgnoreConverterArgument() {
        Character[] input = new Character[]{'I', 'g', 'n', 'o', 'r', 'e'};
        Converter anotherConverter = new Converter(new ConverterOptions()); // a different instance
        assertEquals("Ignore", CharacterArrayConversions.toString(input, anotherConverter));
        assertEquals("Ignore", CharacterArrayConversions.toStringBuilder(input, anotherConverter).toString());
        assertEquals("Ignore", CharacterArrayConversions.toStringBuffer(input, anotherConverter).toString());
    }
}

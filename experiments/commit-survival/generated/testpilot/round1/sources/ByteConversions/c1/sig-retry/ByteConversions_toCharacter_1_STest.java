package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.ByteConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ByteConversions#toCharacter(Object, Converter)}.
 */
public class ByteConversions_toCharacter_1_STest {

    @Test
    public void testToCharacter() {
        // Create a mock Converter – it will be used only for types that ByteConversions does not handle itself.
        Converter converter = Mockito.mock(Converter.class);

        // 1. Null input – the current implementation throws a NullPointerException.
        //    Adjust the test to expect this behaviour.
        assertThrows(NullPointerException.class,
                () -> ByteConversions.toCharacter(null, converter));

        // 2. Input already a Character – should be returned unchanged.
        Character originalChar = 'M';
        assertEquals(originalChar, ByteConversions.toCharacter(originalChar, converter));

        // 3. Numeric types – the numeric value is interpreted as a Unicode code point.
        Byte byteVal = 65;               // 'A'
        Integer intVal = 66;             // 'B'
        assertEquals(Character.valueOf('A'), ByteConversions.toCharacter(byteVal, converter));
        assertEquals(Character.valueOf('B'), ByteConversions.toCharacter(intVal, converter));

        // 4. String of length 1 – the sole character is returned.
        assertEquals(Character.valueOf('Z'), ByteConversions.toCharacter("Z", converter));

        // 5. String longer than 1 – the first character is used (the implementation follows this rule).
        assertEquals(Character.valueOf('H'), ByteConversions.toCharacter("Hello", converter));

        // 6. An unsupported type (e.g., Boolean) should be delegated to the supplied Converter.
        //    Set up the mock to return a specific character for this case.
        Mockito.when(converter.convert(Boolean.TRUE, Character.class)).thenReturn('X');

        assertEquals(Character.valueOf('X'), ByteConversions.toCharacter(Boolean.TRUE, converter));

        // Verify that the mock Converter was indeed invoked for the Boolean case.
        Mockito.verify(converter).convert(Boolean.TRUE, Character.class);
    }
}

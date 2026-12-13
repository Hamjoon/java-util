package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link VoidConversions#toCharacter(Object, Converter)}.
 */
public class VoidConversions_toCharacter_3_STest {

    @Test
    public void testToCharacter() {
        // 1. Null source should return null (no conversion performed)
        assertNull("Null source must produce null", VoidConversions.toCharacter(null, null));

        // 2. Source is already a Character – should be returned unchanged
        Character srcChar = 'A';
        assertSame("Same Character instance should be returned", srcChar,
                VoidConversions.toCharacter(srcChar, null));

        // 3. Source is a single‑character String – should be converted to that character
        assertEquals("String \"B\" should convert to character 'B'",
                Character.valueOf('B'), VoidConversions.toCharacter("B", null));

        // 4. Source is a Number – conversion uses the numeric value as a Unicode code point
        Integer intVal = 67; // Unicode code point for 'C'
        assertEquals("Integer 67 should convert to character 'C'",
                Character.valueOf('C'), VoidConversions.toCharacter(intVal, null));

        // 5. Source is an unknown type – conversion should be delegated to the supplied Converter
        Object unknown = new Object();
        @SuppressWarnings("unchecked")
        Converter<Character> mockConverter = (Converter<Character>) Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(Character.class)))
               .thenReturn('Z');

        Character result = VoidConversions.toCharacter(unknown, mockConverter);
        assertEquals("Delegated conversion should return the mock value 'Z'",
                Character.valueOf('Z'), result);
        // Verify that the mock was actually invoked
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(unknown), Mockito.eq(Character.class));
    }
}

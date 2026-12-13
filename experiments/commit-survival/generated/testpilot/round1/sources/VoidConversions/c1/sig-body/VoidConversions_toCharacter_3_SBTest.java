package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.VoidConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class VoidConversions_toCharacter_3_SBTest {

    @Test
    public void testToCharacter() {
        // The current implementation always returns Character.MIN_VALUE,
        // regardless of the input value or the converter supplied.
        // Verify this contract for a variety of input types.

        // 1. Null input, null converter
        assertEquals(Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter(null, null));

        // 2. Character input, null converter
        assertEquals(Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter('A', null));

        // 3. String input, null converter
        assertEquals(Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter("hello", null));

        // 4. Numeric input, null converter
        assertEquals(Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter(123, null));

        // 5. Any input with a mocked Converter
        Converter mockConverter = Mockito.mock(Converter.class);
        assertEquals(Character.valueOf(Character.MIN_VALUE),
                VoidConversions.toCharacter("any", mockConverter));
    }
}

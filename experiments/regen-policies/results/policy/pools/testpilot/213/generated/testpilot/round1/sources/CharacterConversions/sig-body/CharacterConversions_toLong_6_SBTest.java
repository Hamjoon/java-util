package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toLong_6_SBTest {

    @Test
    public void testToLong() {
        // Arrange – create a mock Converter (the implementation does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – conversion of a primitive char (auto‑boxed to Character)
        long result = CharacterConversions.toLong('A', mockConverter);
        assertEquals(65L, result); // 'A' has Unicode code point 65

        // Act & Assert – conversion of a Character object
        result = CharacterConversions.toLong(Character.valueOf('z'), mockConverter);
        assertEquals((long) 'z', result); // 'z' has Unicode code point 122

        // Act & Assert – unsupported source type should result in a ClassCastException
        try {
            CharacterConversions.toLong("123", mockConverter);
            fail("Expected ClassCastException when converting a String");
        } catch (ClassCastException expected) {
            // expected exception – test passes
        }
    }
}

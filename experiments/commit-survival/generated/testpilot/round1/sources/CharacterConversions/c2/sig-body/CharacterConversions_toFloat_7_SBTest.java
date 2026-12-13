package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class CharacterConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Arrange – a mock Converter (the method under test should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – normal Character conversion
        float resultA = CharacterConversions.toFloat(Character.valueOf('A'), mockConverter);
        assertEquals(65.0f, resultA, 0.0f); // 'A' == 65

        float resultZero = CharacterConversions.toFloat(Character.valueOf('\0'), mockConverter);
        assertEquals(0.0f, resultZero, 0.0f); // null character

        // Verify that the converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert – passing an incompatible type should throw ClassCastException
        try {
            CharacterConversions.toFloat(Integer.valueOf(5), mockConverter);
            fail("Expected ClassCastException when converting non‑Character object");
        } catch (ClassCastException expected) {
            // expected path
        }
    }
}

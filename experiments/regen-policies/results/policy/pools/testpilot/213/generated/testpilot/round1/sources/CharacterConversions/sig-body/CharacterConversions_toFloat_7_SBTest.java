package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 */
public class CharacterConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Normal conversion: a Character should be converted to its numeric Unicode value as a float.
        Character chA = 'A';               // Unicode 65
        float resultA = CharacterConversions.toFloat(chA, null);
        assertEquals(65.0f, resultA, 0.0001f);

        Character chZero = '\u0000';       // Unicode 0
        float resultZero = CharacterConversions.toFloat(chZero, null);
        assertEquals(0.0f, resultZero, 0.0001f);

        Character chCtrl = '\u0010';       // Unicode 16
        float resultCtrl = CharacterConversions.toFloat(chCtrl, null);
        assertEquals(16.0f, resultCtrl, 0.0001f);

        // The method does not use the Converter argument, but we still pass a mock to verify that it is ignored.
        Converter mockConverter = Mockito.mock(Converter.class);
        float resultWithMock = CharacterConversions.toFloat(chA, mockConverter);
        assertEquals(65.0f, resultWithMock, 0.0001f);
        // No interactions should have occurred with the mock.
        Mockito.verifyZeroInteractions(mockConverter);

        // Passing a non‑Character should result in a ClassCastException (the implementation casts directly).
        try {
            CharacterConversions.toFloat(Integer.valueOf(5), null);
            fail("Expected ClassCastException when converting a non‑Character");
        } catch (ClassCastException e) {
            // expected
        }
    }
}

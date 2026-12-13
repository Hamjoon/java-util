package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toCharacter(Object, Converter)}.
 */
public class NumberConversions_toCharacter_26_SBDTest {

    @Test
    public void testToCharacter() {
        // Arrange – a mock Converter that simply returns the supplied value as a Long
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(65, Long.class)).thenReturn(65L);
        Mockito.when(converter.convert(0L, Long.class)).thenReturn(0L);
        Mockito.when(converter.convert(70000, Long.class)).thenReturn(70000L);

        // Act & Assert – valid conversions
        char fromInt = NumberConversions.toCharacter(65, converter);
        assertEquals('A', fromInt);

        char fromLong = NumberConversions.toCharacter(0L, converter);
        assertEquals('\0', fromLong);

        // Act & Assert – out‑of‑range conversion should throw IllegalArgumentException
        try {
            NumberConversions.toCharacter(70000, converter);
            fail("Expected IllegalArgumentException for value out of char range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("out of range"));
        }
    }
}

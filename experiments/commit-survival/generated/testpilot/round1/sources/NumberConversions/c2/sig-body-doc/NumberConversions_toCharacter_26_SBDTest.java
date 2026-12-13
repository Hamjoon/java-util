package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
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
        // Create a mock Converter that will be used by NumberConversions#toLong internally.
        Converter converter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // Successful conversion: an Integer within the char range (65 -> 'A')
        // --------------------------------------------------------------------
        Mockito.when(converter.convert(Mockito.eq(65), Mockito.eq(Long.class)))
               .thenReturn(65L);
        char ch = NumberConversions.toCharacter(65, converter);
        assertEquals('A', ch);

        // --------------------------------------------------------------------
        // Failure conversion: a value outside the char range (70_000)
        // --------------------------------------------------------------------
        Mockito.when(converter.convert(Mockito.eq(70_000), Mockito.eq(Long.class)))
               .thenReturn(70_000L);
        try {
            NumberConversions.toCharacter(70_000, converter);
            fail("Expected IllegalArgumentException for value out of char range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                       Matchers.containsString("out of range"));
        }
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterArrayConversions#toStringBuffer(Object, Converter)}.
 */
public class CharacterArrayConversions_toStringBuffer_3_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a Character array containing normal characters and a null element.
        Character[] input = new Character[] { 'x', null, 'y', 'z' };

        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test.
        StringBuffer result = CharacterArrayConversions.toStringBuffer(input, mockConverter);

        // Assert: the resulting StringBuffer should contain the characters in order,
        // with the null element rendered as the string "null".
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertEquals("xnullyz", result.toString());

        // Additional sanity checks using Hamcrest matchers.
        assertThat(result.length(), Matchers.is(7));
        assertThat(result.charAt(0), Matchers.is('x'));
        assertThat(result.subSequence(1, 5).toString(), Matchers.is("null"));
    }
}

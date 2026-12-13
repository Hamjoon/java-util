package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class CharacterArrayConversions_toStringBuffer_3_SBTest {

    @Test
    public void testToStringBuffer() {
        // Arrange: create a Character array and a mock Converter (not used by the method)
        Character[] chars = new Character[] { 'J', 'U', 'N', 'I', 'T' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static method under test
        StringBuffer result = CharacterArrayConversions.toStringBuffer(chars, mockConverter);

        // Assert: verify the result is a StringBuffer with the expected content and length
        assertNotNull("Resulting StringBuffer should not be null", result);
        assertThat("StringBuffer content should match concatenated characters",
                result.toString(), Matchers.equalTo("JUNIT"));
        assertEquals("StringBuffer length should equal the number of characters",
                chars.length, result.length());

        // Verify that the mock Converter was not interacted with (method does not use it)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

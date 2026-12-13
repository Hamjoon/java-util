package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterArrayConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterArrayConversions_toString_1_SBTest {

    @Test
    public void testToString() {
        // Arrange: create a Character array and a mock Converter (not used by the method)
        Character[] chars = new Character[] { 'J', 'u', 'n', 'i', 't', '4' };
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the static toString method
        String result = CharacterArrayConversions.toString(chars, mockConverter);

        // Assert: verify the result is the concatenated string
        assertEquals("JUnit4", result);

        // Additionally, ensure the converter was never interacted with
        // Using verifyNoInteractions which is available in recent Mockito versions
        Mockito.verifyNoInteractions(mockConverter);
    }
}

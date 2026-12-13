package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigInteger;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class CharacterConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger() {
        // Arrange: create a mock Converter (the method under test does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: convert a Character value to BigInteger
        Character inputChar = 'Z';
        BigInteger result = CharacterConversions.toBigInteger(inputChar, mockConverter);

        // Assert: the result should be the numeric value of the character
        BigInteger expected = BigInteger.valueOf('Z'); // 'Z' == 90
        assertThat(result, is(equalTo(expected)));

        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}

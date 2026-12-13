package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import com.cedarsoftware.util.convert.Converter;

public class BooleanConversions_toByte_1_SBTest {

    @Test
    public void testToByte() {
        // Arrange: create a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to BYTE_ONE (value 1)
        Byte resultTrue = BooleanConversions.toByte(Boolean.TRUE, mockConverter);
        assertNotNull("Result for Boolean.TRUE should not be null", resultTrue);
        assertEquals("Byte value for true should be 1", (byte) 1, resultTrue.byteValue());

        // Act & Assert: false should map to BYTE_ZERO (value 0)
        Byte resultFalse = BooleanConversions.toByte(Boolean.FALSE, mockConverter);
        assertNotNull("Result for Boolean.FALSE should not be null", resultFalse);
        assertEquals("Byte value for false should be 0", (byte) 0, resultFalse.byteValue());

        // Act & Assert: passing null should throw NullPointerException
        try {
            BooleanConversions.toByte(null, mockConverter);
            fail("Expected NullPointerException when passing null as the Boolean source");
        } catch (NullPointerException e) {
            // Expected exception
        }

        // Verify that the mock Converter was never interacted with (method should ignore it)
        Mockito.verifyNoInteractions(mockConverter);
    }
}

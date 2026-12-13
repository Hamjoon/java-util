package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toShort_2_SBTest {

    @Test
    public void testToShort() {
        // Arrange: a mock Converter (not used by the method but required by signature)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true Boolean should map to Short 1
        Short trueResult = BooleanConversions.toShort(Boolean.TRUE, mockConverter);
        assertEquals(Short.valueOf((short) 1), trueResult);

        // Act & Assert: false Boolean should map to Short 0
        Short falseResult = BooleanConversions.toShort(Boolean.FALSE, mockConverter);
        assertEquals(Short.valueOf((short) 0), falseResult);

        // Act & Assert: null input should throw NullPointerException
        try {
            BooleanConversions.toShort(null, mockConverter);
            fail("Expected NullPointerException when converting null Boolean");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toAtomicBoolean_6_SBTest {

    @Test
    public void testToAtomicBoolean() {
        // Arrange – a mock Converter that should never be touched
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – true value
        AtomicBoolean resultTrue = BooleanConversions.toAtomicBoolean(Boolean.TRUE, mockConverter);
        // Assert – result reflects the Boolean value
        assertNotNull(resultTrue);
        assertTrue(resultTrue.get());

        // Act – false value
        AtomicBoolean resultFalse = BooleanConversions.toAtomicBoolean(Boolean.FALSE, mockConverter);
        // Assert – result reflects the Boolean value
        assertNotNull(resultFalse);
        assertFalse(resultFalse.get());

        // Verify that the Converter was never used
        Mockito.verifyZeroInteractions(mockConverter);

        // Verify that a null input causes a NullPointerException (due to autounboxing)
        try {
            BooleanConversions.toAtomicBoolean(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}

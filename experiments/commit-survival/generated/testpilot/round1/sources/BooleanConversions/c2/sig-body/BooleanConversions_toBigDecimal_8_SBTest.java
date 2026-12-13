package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class BooleanConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a mock Converter (the method should ignore it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should map to BigDecimal.ONE
        assertEquals(BigDecimal.ONE, BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter));

        // Act & Assert: false should map to BigDecimal.ZERO
        assertEquals(BigDecimal.ZERO, BooleanConversions.toBigDecimal(Boolean.FALSE, mockConverter));

        // Act & Assert: null should throw NullPointerException (cast to Boolean yields null, then NPE on unboxing)
        try {
            BooleanConversions.toBigDecimal(null, mockConverter);
            fail("Expected NullPointerException when converting null");
        } catch (NullPointerException expected) {
            // expected
        }

        // Act & Assert: non‑Boolean input should throw ClassCastException
        try {
            BooleanConversions.toBigDecimal("true", mockConverter);
            fail("Expected ClassCastException when converting non‑Boolean");
        } catch (ClassCastException expected) {
            // expected
        }

        // Verify that the mock Converter was never interacted with
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

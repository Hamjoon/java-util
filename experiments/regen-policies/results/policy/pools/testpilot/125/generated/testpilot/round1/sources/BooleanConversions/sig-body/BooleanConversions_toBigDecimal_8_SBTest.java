package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import org.mockito.Mockito;

/**
 * Tests for {@link BooleanConversions#toBigDecimal(Object, Converter)}.
 */
public class BooleanConversions_toBigDecimal_8_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true Boolean should map to BigDecimal.ONE
        BigDecimal trueResult = BooleanConversions.toBigDecimal(Boolean.TRUE, mockConverter);
        assertEquals("Boolean.TRUE should convert to BigDecimal.ONE", BigDecimal.ONE, trueResult);

        // Act & Assert: false Boolean should map to BigDecimal.ZERO
        BigDecimal falseResult = BooleanConversions.toBigDecimal(Boolean.FALSE, mockConverter);
        assertEquals("Boolean.FALSE should convert to BigDecimal.ZERO", BigDecimal.ZERO, falseResult);

        // Act & Assert: null input should throw NullPointerException (due to unboxing)
        try {
            BooleanConversions.toBigDecimal(null, mockConverter);
            fail("Expected NullPointerException when converting null Boolean");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}

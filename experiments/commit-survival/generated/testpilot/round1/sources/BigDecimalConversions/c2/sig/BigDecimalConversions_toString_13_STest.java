package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#toString(Object, Converter)}.
 */
public class BigDecimalConversions_toString_13_STest {

    @Test
    public void testToString() {
        // Arrange: a mock Converter (the method should not need to invoke it for BigDecimal)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: normal BigDecimal conversion
        BigDecimal bd = new BigDecimal("12345.6789");
        String result = BigDecimalConversions.toString(bd, mockConverter);
        assertEquals("12345.6789", result);
        // The converter should not have been used for a direct BigDecimal conversion
        Mockito.verifyZeroInteractions(mockConverter);

        // Act & Assert: null input should yield null output
        assertNull(BigDecimalConversions.toString(null, mockConverter));
    }
}

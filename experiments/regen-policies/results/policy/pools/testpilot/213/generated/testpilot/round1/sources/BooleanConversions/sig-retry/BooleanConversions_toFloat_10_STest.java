package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BooleanConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class BooleanConversions_toFloat_10_STest {

    @Test
    public void testToFloat_TrueAndFalse() {
        // Arrange: create a mock Converter – it should not be used for Boolean inputs
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: true should become 1.0f
        Float resultTrue = BooleanConversions.toFloat(Boolean.TRUE, mockConverter);
        assertEquals(Float.valueOf(1.0f), resultTrue);

        // Act & Assert: false should become 0.0f
        Float resultFalse = BooleanConversions.toFloat(Boolean.FALSE, mockConverter);
        assertEquals(Float.valueOf(0.0f), resultFalse);

        // Verify: the mock Converter was never invoked
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToFloat_NullInput() {
        // Arrange: create a mock Converter – it should not be used for null input
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: null input should throw NullPointerException (current implementation behavior)
        assertThrows(NullPointerException.class,
                () -> BooleanConversions.toFloat(null, mockConverter));

        // Verify: the mock Converter was never invoked
        Mockito.verifyNoInteractions(mockConverter);
    }
}

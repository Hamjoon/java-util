package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toLongZero(Object, Converter)}.
 */
public class NumberConversions_toLongZero_8_SBTest {

    @Test
    public void testToLongZero() {
        // Arrange: create a mock Converter – it should never be invoked.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: the method must always return Long zero, regardless of the input.
        Object[] testValues = { null, "123", 456, new Object(), Long.MAX_VALUE };
        for (Object value : testValues) {
            Long result = NumberConversions.toLongZero(value, mockConverter);
            assertThat("Result should be Long zero for input: " + value, result, is(0L));
        }

        // Verify that the mock converter was never used.
        Mockito.verifyZeroInteractions(mockConverter);
    }
}

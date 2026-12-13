package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toIntZero(Object, Converter)}.
 */
public class NumberConversions_toIntZero_6_SBTest {

    @Test
    public void testToIntZero() {
        // Arrange: create a mock Converter – the method should never invoke it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: various inputs should all return Integer zero.
        assertThat(NumberConversions.toIntZero(null, null), is(Integer.valueOf(0)));
        assertThat(NumberConversions.toIntZero(null, mockConverter), is(Integer.valueOf(0)));
        assertThat(NumberConversions.toIntZero("123", null), is(Integer.valueOf(0)));
        assertThat(NumberConversions.toIntZero(456, mockConverter), is(Integer.valueOf(0)));
        assertThat(NumberConversions.toIntZero(new Object(), mockConverter), is(Integer.valueOf(0)));

        // Verify that the mock Converter was never used.
        // In newer versions of Mockito the method is called verifyNoInteractions.
        Mockito.verifyNoInteractions(mockConverter);
    }
}

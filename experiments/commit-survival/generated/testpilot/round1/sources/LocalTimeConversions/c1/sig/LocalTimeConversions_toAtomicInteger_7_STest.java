package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link LocalTimeConversions#toAtomicInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicInteger_7_STest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – create a mock Converter that knows how to turn a String into an Integer
        Converter mockConverter = Mockito.mock(Converter.class);
        String source = "42";
        Integer expectedInt = 42;
        Mockito.when(mockConverter.convert(source, Integer.class)).thenReturn(expectedInt);

        // Act – invoke the method under test
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, mockConverter);

        // Assert – the result must be a non‑null AtomicInteger with the expected value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertThat("AtomicInteger should contain the converted int value", result.get(), is(expectedInt));

        // Verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Integer.class);
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}

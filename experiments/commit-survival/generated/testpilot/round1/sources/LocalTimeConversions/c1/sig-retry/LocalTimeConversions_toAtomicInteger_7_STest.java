package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.time.LocalTime;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link LocalTimeConversions#toAtomicInteger(Object, Converter)}.
 */
public class LocalTimeConversions_toAtomicInteger_7_STest {

    @Test
    public void testToAtomicInteger() {
        // Arrange – a LocalTime instance (the method expects a LocalTime, not a String)
        LocalTime source = LocalTime.of(0, 0, 42); // 42 seconds after midnight
        int expectedValue = source.toSecondOfDay();

        // The Converter is not used by this conversion, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        AtomicInteger result = LocalTimeConversions.toAtomicInteger(source, mockConverter);

        // Assert – the result must be a non‑null AtomicInteger with the expected value
        assertNotNull("Resulting AtomicInteger should not be null", result);
        assertThat("AtomicInteger should contain the converted int value", result.get(), is(expectedValue));

        // Verify that the converter was not interacted with (the conversion is direct from LocalTime)
        Mockito.verifyNoInteractions(mockConverter);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toBigDecimal(Object, Converter)}.
 */
public class DateConversions_toBigDecimal_8_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange: create a mock Converter that returns a known BigDecimal for a specific input.
        Converter mockConverter = Mockito.mock(Converter.class);
        String input = "123.45";
        BigDecimal expected = new BigDecimal("123.45");

        // The DateConversions implementation is expected to delegate to the Converter
        // for non‑date objects. We therefore stub the mock to return the expected value.
        Mockito.when(mockConverter.convert(Mockito.eq(input), Mockito.eq(BigDecimal.class)))
               .thenReturn(expected);

        // Act: invoke the static method under test.
        BigDecimal actual = DateConversions.toBigDecimal(input, mockConverter);

        // Assert: the result should be the BigDecimal supplied by the mock Converter.
        assertThat("The conversion should return the BigDecimal provided by the mock Converter",
                   actual, is(expected));

        // Verify that the mock was used exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(Mockito.eq(input), Mockito.eq(BigDecimal.class));
    }
}

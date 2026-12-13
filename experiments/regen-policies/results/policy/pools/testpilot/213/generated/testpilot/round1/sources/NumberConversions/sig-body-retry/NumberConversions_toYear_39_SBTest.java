package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.time.Year;

/**
 * Tests for {@link NumberConversions#toYear(Object, Converter)}.
 */
public class NumberConversions_toYear_39_SBTest {

    @Test
    public void testToYear() {
        // Arrange: create a mock Converter (the method does not use it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: Integer input
        Integer intInput = 2021;
        Year intResult = NumberConversions.toYear(intInput, mockConverter);
        assertEquals("Year should be derived from shortValue of Integer",
                Year.of((short) intInput.intValue()), intResult);

        // Act & Assert: Double input (fractional part should be discarded by shortValue)
        Double doubleInput = 1999.9;
        Year doubleResult = NumberConversions.toYear(doubleInput, mockConverter);
        assertEquals("Year should be derived from shortValue of Double (fraction discarded)",
                Year.of((short) doubleInput.shortValue()), doubleResult);

        // Verify that the converter was never interacted with
        Mockito.verifyNoInteractions(mockConverter);
    }
}

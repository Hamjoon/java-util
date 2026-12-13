package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DurationConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.time.Duration;

/**
 * Tests for {@link DurationConversions#toDouble(Object, Converter)}.
 */
public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble() {
        // 1. Direct numeric conversion – Integer
        Object intInput = Integer.valueOf(42);
        double intResult = DurationConversions.toDouble(intInput, null);
        assertThat(intResult, is(42.0));

        // 2. Direct numeric conversion – Double
        Object doubleInput = Double.valueOf(3.1415);
        double doubleResult = DurationConversions.toDouble(doubleInput, null);
        assertThat(doubleResult, is(closeTo(3.1415, 0.000001)));

        // 3. String conversion
        Object stringInput = "2.71828";
        double stringResult = DurationConversions.toDouble(stringInput, null);
        assertThat(stringResult, is(closeTo(2.71828, 0.000001)));

        // 4. java.time.Duration conversion (seconds as double)
        Object durationInput = Duration.ofSeconds(10);
        double durationResult = DurationConversions.toDouble(durationInput, null);
        assertThat(durationResult, is(10.0));

        // 5. Fallback to supplied Converter for an unknown type
        Object unknownInput = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // Simulate that the converter knows how to turn the unknown object into a Double
        Mockito.when(mockConverter.convert(unknownInput, Double.class)).thenReturn(7.77);
        double fallbackResult = DurationConversions.toDouble(unknownInput, mockConverter);
        assertThat(fallbackResult, is(closeTo(7.77, 0.000001)));

        // Verify that the mock was indeed called
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert(unknownInput, Double.class);
    }
}

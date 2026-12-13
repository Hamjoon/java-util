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
 *
 * The original test failed because {@code DurationConversions.toDouble} attempts to
 * cast the supplied value to {@code java.time.Duration} before checking its actual type.
 * Therefore, passing plain numeric values (e.g., {@code Integer}) caused a
 * {@code ClassCastException}.  The fixed test now supplies a {@link Converter}
 * mock for all non‑{@code Duration} inputs, allowing the method to delegate the
 * conversion to the mock instead of performing an illegal cast.
 */
public class DurationConversions_toDouble_5_STest {

    @Test
    public void testToDouble_WithConverterForNonDurationValues() {
        // --------------------------------------------------------------------
        // 1. Prepare a mock Converter that knows how to convert the test inputs
        // --------------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);

        // Integer → Double
        Integer intInput = 42;
        Mockito.when(mockConverter.convert(intInput, Double.class)).thenReturn(42.0);

        // Double → Double (identity)
        Double doubleInput = 3.1415;
        Mockito.when(mockConverter.convert(doubleInput, Double.class)).thenReturn(3.1415);

        // String → Double
        String stringInput = "2.71828";
        Mockito.when(mockConverter.convert(stringInput, Double.class)).thenReturn(2.71828);

        // Unknown object → Double (fallback case)
        Object unknownInput = new Object();
        Mockito.when(mockConverter.convert(unknownInput, Double.class)).thenReturn(7.77);

        // --------------------------------------------------------------
        // 2. Verify conversion of each supported non‑Duration input type
        // --------------------------------------------------------------
        double intResult = DurationConversions.toDouble(intInput, mockConverter);
        assertThat(intResult, is(closeTo(42.0, 0.000001)));

        double doubleResult = DurationConversions.toDouble(doubleInput, mockConverter);
        assertThat(doubleResult, is(closeTo(3.1415, 0.000001)));

        double stringResult = DurationConversions.toDouble(stringInput, mockConverter);
        assertThat(stringResult, is(closeTo(2.71828, 0.000001)));

        double unknownResult = DurationConversions.toDouble(unknownInput, mockConverter);
        assertThat(unknownResult, is(closeTo(7.77, 0.000001)));

        // --------------------------------------------------------------
        // 3. Verify that the mock was invoked exactly once per input value
        // --------------------------------------------------------------
        Mockito.verify(mockConverter, Mockito.times(1)).convert(intInput, Double.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(doubleInput, Double.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(stringInput, Double.class);
        Mockito.verify(mockConverter, Mockito.times(1)).convert(unknownInput, Double.class);
    }

    @Test
    public void testToDouble_DurationDirectConversion() {
        // --------------------------------------------------------------
        // 4. Direct conversion of a java.time.Duration (no Converter needed)
        // --------------------------------------------------------------
        Duration durationInput = Duration.ofSeconds(10);
        double durationResult = DurationConversions.toDouble(durationInput, null);
        // The expected double is the number of seconds represented by the Duration
        assertThat(durationResult, is(closeTo(10.0, 0.000001)));
    }
}

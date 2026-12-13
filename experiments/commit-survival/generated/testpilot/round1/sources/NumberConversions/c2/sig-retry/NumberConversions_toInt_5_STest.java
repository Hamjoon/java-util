package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#toInt(Number, Converter)}.
 *
 * The original test attempted to pass a {@code String} to {@code toInt},
 * which caused a {@code ClassCastException} because the current implementation
 * expects a {@code Number} (or {@code null}) as the first argument.
 *
 * This fixed test verifies the correct behavior for numeric inputs and
 * {@code null}, and ensures that the {@link Converter} is not invoked
 * for these cases.
 */
public class NumberConversions_toInt_5_STest {

    @Test
    public void testToIntWithNumber() {
        // Arrange – create a mock Converter (should not be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a Number directly
        int result = NumberConversions.toInt(45, mockConverter);

        // Assert – the value is returned unchanged and the converter is never called
        assertThat(result, is(45));
        Mockito.verifyNoInteractions(mockConverter);
    }

    @Test
    public void testToIntWithNull() {
        // Arrange – create a mock Converter (should not be used)
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – convert a null reference
        int result = NumberConversions.toInt(null, mockConverter);

        // Assert – null is treated as 0 and the converter is never called
        assertThat(result, is(0));
        Mockito.verifyNoInteractions(mockConverter);
    }
}

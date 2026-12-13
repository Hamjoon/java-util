package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.AtomicBooleanConversions;
import org.junit.Test;
import org.mockito.Mockito;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AtomicBooleanConversions_toFloat_5_STest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        // When the converter is asked to convert an Integer to Float, return the expected Float value.
        Mockito.when(mockConverter.convert(5, Float.class)).thenReturn(5.0f);

        // Act & Assert
        // 1. AtomicBoolean true should become 1.0f
        Float trueResult = AtomicBooleanConversions.toFloat(new AtomicBoolean(true), mockConverter);
        assertThat(trueResult, is(1.0f));

        // 2. AtomicBoolean false should become 0.0f
        Float falseResult = AtomicBooleanConversions.toFloat(new AtomicBoolean(false), mockConverter);
        assertThat(falseResult, is(0.0f));

        // 3. Non‑AtomicBoolean input should be delegated to the Converter
        Float intResult = AtomicBooleanConversions.toFloat(5, mockConverter);
        assertThat(intResult, is(5.0f));
        // Verify that the mock converter was invoked exactly once with the expected arguments.
        Mockito.verify(mockConverter, Mockito.times(1)).convert(5, Float.class);

        // 4. Null input should return null without invoking the converter
        Float nullResult = AtomicBooleanConversions.toFloat(null, mockConverter);
        assertNull(nullResult);
        // No additional interactions after the previous verify
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}

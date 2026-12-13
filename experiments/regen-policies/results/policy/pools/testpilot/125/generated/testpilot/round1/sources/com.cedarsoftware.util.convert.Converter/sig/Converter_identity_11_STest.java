package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for the static {@code Converter.identity(T, Converter)} method.
 */
public class Converter_identity_11_STest {

    @Test
    public void testIdentity() {
        // Arrange – a simple value and a mock Converter
        String original = "identity-test";
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act – call identity with a non‑null converter
        String resultWithConverter = Converter.identity(original, mockConverter);

        // Assert – the returned reference must be the same as the original
        assertSame("identity should return the same instance when a converter is supplied", original, resultWithConverter);
        // Verify that the mock converter was not used at all (identity must be a no‑op)
        Mockito.verifyZeroInteractions(mockConverter);

        // Act – call identity with a null converter
        String resultWithNull = Converter.identity(original, null);

        // Assert – still the same instance
        assertSame("identity should return the same instance when converter is null", original, resultWithNull);
    }
}

package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.CharacterConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link CharacterConversions#toFloat(Object, Converter)}.
 */
public class CharacterConversions_toFloat_7_SBTest {

    @Test
    public void testToFloat() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert: conversion of a simple character
        Character chA = Character.valueOf('A'); // Unicode 65
        float resultA = CharacterConversions.toFloat(chA, mockConverter);
        assertEquals(65.0f, resultA, 0.0001f);

        // Act & Assert: conversion of a non‑ASCII character
        Character chOmega = Character.valueOf('\u03A9'); // Unicode 937
        float resultOmega = CharacterConversions.toFloat(chOmega, mockConverter);
        assertEquals(937.0f, resultOmega, 0.0001f);

        // Act & Assert: passing a non‑Character should result in a ClassCastException
        try {
            Integer notAChar = Integer.valueOf(5);
            CharacterConversions.toFloat(notAChar, mockConverter);
            fail("Expected ClassCastException when passing a non‑Character object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
            assertThat(e.getMessage(), Matchers.containsString("java.lang.Integer"));
        }

        // Act & Assert: passing null should also throw a NullPointerException (or ClassCastException depending on implementation)
        try {
            CharacterConversions.toFloat(null, mockConverter);
            fail("Expected NullPointerException or ClassCastException when passing null");
        } catch (Exception e) {
            assertTrue(e instanceof NullPointerException || e instanceof ClassCastException);
        }
    }
}

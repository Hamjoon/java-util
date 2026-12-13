package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomChar_Test {

    @Mock
    private Random mockRandom;

    private static Stream<Arguments> uppercaseProvider() {
        return Stream.of(Arguments.of(0, "A", "When nextInt returns 0 the uppercase character should be 'A'"), Arguments.of(25, "Z", "When nextInt returns 25 the uppercase character should be 'Z'"));
    }

    private static Stream<Arguments> lowercaseProvider() {
        return Stream.of(Arguments.of(0, "a", "When nextInt returns 0 the lowercase character should be 'a'"), Arguments.of(25, "z", "When nextInt returns 25 the lowercase character should be 'z'"));
    }

    @Test
    void getRandomChar_upperCase_true_returnsUpperCaseLetter() {
        // Arrange
        // 0 -> 'A'
        when(mockRandom.nextInt(26)).thenReturn(0);
        // Act
        String result = StringUtilities.getRandomChar(mockRandom, true);
        // Assert
        assertEquals("A", result);
        verify(mockRandom, times(1)).nextInt(26);
    }

    @Test
    void getRandomChar_upperCase_false_returnsLowerCaseLetter() {
        // Arrange
        // 25 -> 'z'
        when(mockRandom.nextInt(26)).thenReturn(25);
        // Act
        String result = StringUtilities.getRandomChar(mockRandom, false);
        // Assert
        assertEquals("z", result);
        verify(mockRandom, times(1)).nextInt(26);
    }

    @Test
    void getRandomChar_multipleCalls_produceDifferentLettersAccordingToRandom() {
        // Arrange: sequence 1, 2, 3
        when(mockRandom.nextInt(26)).thenReturn(// 'B' or 'b'
        1).thenReturn(// 'C' or 'c'
        2).thenReturn(// 'D' or 'd'
        3);
        // Act & Assert
        assertEquals("B", StringUtilities.getRandomChar(mockRandom, true));
        assertEquals("c", StringUtilities.getRandomChar(mockRandom, false));
        assertEquals("D", StringUtilities.getRandomChar(mockRandom, true));
        verify(mockRandom, times(3)).nextInt(26);
    }

    @Test
    void getRandomChar_randomReturnsNegative_throwsIllegalArgumentException() {
        // Arrange: Random.nextInt can only return non‑negative values,
        // but we simulate a faulty Random implementation.
        when(mockRandom.nextInt(26)).thenReturn(-1);
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomChar(mockRandom, true));
    }

    @ParameterizedTest(name = "[{index}] nextInt={0} → {1}")
    @MethodSource("uppercaseProvider")
    void getRandomChar_uppercaseParameterized(int nextInt, String expected, String description) {
        // Arrange
        when(mockRandom.nextInt(26)).thenReturn(nextInt);
        // Act
        String result = StringUtilities.getRandomChar(mockRandom, true);
        // Assert
        assertEquals(expected, result, description);
        verify(mockRandom, times(1)).nextInt(26);
    }

    @ParameterizedTest(name = "[{index}] nextInt={0} → {1}")
    @MethodSource("lowercaseProvider")
    void getRandomChar_lowercaseParameterized(int nextInt, String expected, String description) {
        // Arrange
        when(mockRandom.nextInt(26)).thenReturn(nextInt);
        // Act
        String result = StringUtilities.getRandomChar(mockRandom, false);
        // Assert
        assertEquals(expected, result, description);
        verify(mockRandom, times(1)).nextInt(26);
    }

    @Test
    void getRandomChar_nullRandom_throwsNullPointerException() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> StringUtilities.getRandomChar(null, true));
    }
}

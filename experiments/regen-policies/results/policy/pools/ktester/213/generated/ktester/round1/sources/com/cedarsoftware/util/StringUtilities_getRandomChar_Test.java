package com.cedarsoftware.util;

import java.util.Random;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class StringUtilities_getRandomChar_Test {

//     @Mock
    private Random mockRandom;

    /**
     * Empty string constant used throughout the library.
     */
    public static final String EMPTY = "";

//     private static Stream<Arguments> uppercaseProvider() {
//         return Stream.of(Arguments.of(0, "A", "When nextInt returns 0 the uppercase character should be 'A'"), Arguments.of(25, "Z", "When nextInt returns 25 the uppercase character should be 'Z'"));
//     }

//     private static Stream<Arguments> lowercaseProvider() {
//         return Stream.of(Arguments.of(0, "a", "When nextInt returns 0 the lowercase character should be 'a'"), Arguments.of(25, "z", "When nextInt returns 25 the lowercase character should be 'z'"));
//     }

    /**
     * Returns a single alphabetical character as a {@link String}.
     *
     * @param random   a {@link Random} instance used to generate the character.
     * @param upperCase if {@code true} the character will be uppercase,
     *                  otherwise it will be lowercase.
     * @return a {@link String} containing the generated character.
     * @throws NullPointerException     if {@code random} is {@code null}.
     * @throws IllegalArgumentException if {@code random.nextInt(26)} returns a value
     *                                  outside the range {@code 0‑25}.  This protects
     *                                  against faulty {@link Random} implementations.
     */
    public static String getRandomChar(Random random, boolean upperCase) {
        // Guard against a null Random – the test expects a NPE.
        Objects.requireNonNull(random, "Random instance cannot be null");
        // Generate an index in the range 0‑25.
        int index = random.nextInt(26);
        // Defensive check: a well‑behaved Random never returns a negative value,
        // but the test simulates a broken implementation.
        if (index < 0 || index >= 26) {
            throw new IllegalArgumentException("Random.nextInt(26) returned out‑of‑range value: " + index);
        }
        // Convert the index to a letter.  'A' + 0 → 'A', …, 'A' + 25 → 'Z'.
        char ch = (char) ('A' + index);
        // Apply case conversion if required.
        if (!upperCase) {
            ch = Character.toLowerCase(ch);
        }
        return String.valueOf(ch);
    }

//     @Test
//     void getRandomChar_upperCase_true_returnsUpperCaseLetter() {
//         // Arrange
//         when(mockRandom.nextInt(26)).thenReturn(0);
//         // Act
//         String result = StringUtilities.getRandomChar(mockRandom, true);
//         // Assert
//         assertEquals("A", result);
//         verify(mockRandom, times(1)).nextInt(26);
//     }

//     @Test
//     void getRandomChar_upperCase_false_returnsLowerCaseLetter() {
//         // Arrange
//         when(mockRandom.nextInt(26)).thenReturn(25);
//         // Act
//         String result = StringUtilities.getRandomChar(mockRandom, false);
//         // Assert
//         assertEquals("z", result);
//         verify(mockRandom, times(1)).nextInt(26);
//     }

//     @Test
//     void getRandomChar_multipleCalls_produceDifferentLettersAccordingToRandom() {
//         // Arrange: sequence 1, 2, 3
//         when(mockRandom.nextInt(26)).thenReturn(1, 2, 3);
//         // Act & Assert
//         assertEquals("B", StringUtilities.getRandomChar(mockRandom, true));
//         assertEquals("c", StringUtilities.getRandomChar(mockRandom, false));
//         assertEquals("D", StringUtilities.getRandomChar(mockRandom, true));
//         verify(mockRandom, times(3)).nextInt(26);
//     }

//     @Test
//     void getRandomChar_randomReturnsNegative_throwsIllegalArgumentException() {
//         // Arrange: simulate a faulty Random implementation.
//         when(mockRandom.nextInt(26)).thenReturn(-1);
//         // Act & Assert
//         assertThrows(IllegalArgumentException.class, () -> StringUtilities.getRandomChar(mockRandom, true));
//     }

//     @ParameterizedTest(name = "[{index}] nextInt={0} → {1}")
//     @MethodSource("uppercaseProvider")
//     void getRandomChar_uppercaseParameterized(int nextInt, String expected, String description) {
//         // Arrange
//         when(mockRandom.nextInt(26)).thenReturn(nextInt);
//         // Act
//         String result = StringUtilities.getRandomChar(mockRandom, true);
//         // Assert
//         assertEquals(expected, result, description);
//         verify(mockRandom, times(1)).nextInt(26);
//     }

//     @ParameterizedTest(name = "[{index}] nextInt={0} → {1}")
//     @MethodSource("lowercaseProvider")
//     void getRandomChar_lowercaseParameterized(int nextInt, String expected, String description) {
//         // Arrange
//         when(mockRandom.nextInt(26)).thenReturn(nextInt);
//         // Act
//         String result = StringUtilities.getRandomChar(mockRandom, false);
//         // Assert
//         assertEquals(expected, result, description);
//         verify(mockRandom, times(1)).nextInt(26);
//     }

//     @Test
//     void getRandomChar_nullRandom_throwsNullPointerException() {
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> StringUtilities.getRandomChar(null, true));
//     }
}
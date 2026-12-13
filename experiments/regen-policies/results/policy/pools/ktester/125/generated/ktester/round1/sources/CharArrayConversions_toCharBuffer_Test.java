package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toCharBuffer_Test {

    @Mock
    private Converter // injected by Mockito
    mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Mockito creates and injects the mockConverter automatically.
        // Ensure the mock has no prior interactions.
        clearInvocations(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that the Converter mock was never used by the method under test.
        verifyNoInteractions(mockConverter);
    }

    /**
     * Supplies the arguments for {@link #testToCharBufferExceptions}.
     */
    private static Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of("When 'from' is not a char[] (e.g., an int[]), the cast fails and a ClassCastException is thrown.", new int[] { 1, 2, 3 }, ClassCastException.class), Arguments.of("When 'from' is null, CharBuffer.wrap(null) throws NullPointerException.", null, NullPointerException.class));
    }

    @Test
    void toCharBuffer_wrapsCharArrayCorrectly() {
        char[] source = { 'J', 'a', 'v', 'a' };
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, mockConverter);
        assertNotNull(buffer, "Returned CharBuffer should not be null");
        assertEquals(source.length, buffer.remaining(), "CharBuffer should contain the same number of characters as the source array");
        // The CharBuffer returned by CharBuffer.wrap() shares the backing array.
        assertArrayEquals(source, buffer.array(), "The underlying array of the CharBuffer should be identical to the source array");
        // Spot‑check a few positions.
        assertEquals('J', buffer.get(0));
        assertEquals('a', buffer.get(1));
        assertEquals('v', buffer.get(2));
        assertEquals('a', buffer.get(3));
    }

    @Test
    void toCharBuffer_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toCharBuffer(null, mockConverter), "Passing a null source should result in NullPointerException");
    }

    @Test
    void toCharBuffer_invalidSourceType_throwsClassCastException() {
        Object notCharArray = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharBuffer(notCharArray, mockConverter), "Passing a non‑char[] source should result in ClassCastException");
    }

    /**
     * Exception‑driven tests for {@code toCharBuffer}.
     *
     * <p>Two scenarios are covered:
     * <ul>
     *   <li>When {@code from} is not a {@code char[]} (e.g., an {@code int[]}),
     *       a {@link ClassCastException} is expected.</li>
     *   <li>When {@code from} is {@code null}, a {@link NullPointerException}
     *       is expected because {@link CharBuffer#wrap(char[])} does not accept {@code null}.</li>
     * </ul>
     * The {@code Converter} argument is deliberately passed as {@code null}
     * because the method under test does not use it.
     * </p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCases")
    void testToCharBufferExceptions(String description, Object from, Class<? extends Throwable> expectedException) {
        // Act & Assert
        assertThrows(expectedException, () -> CharArrayConversions.toCharBuffer(from, null), description);
    }
}

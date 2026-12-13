package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toStringBuilder_Test {

    @Mock
    private Converter // mock – the method does not use it
    mockConverter;

    private AutoCloseable mocks;

    /**
     * Simple POJO used only for its overridden {@code toString()} implementation.
     */
    private static final class DummyObject {

        private final String payload;

        DummyObject(String payload) {
            this.payload = payload;
        }

        @Override
        public String toString() {
            return "DummyObject:" + payload;
        }
    }

    /**
     * Object whose {@code toString()} returns a custom non‑null string.
     */
    private static final class CustomToString {

        private final String value;

        CustomToString(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * Object whose {@code toString()} returns {@code null}.
     */
    private static final class CustomToStringNull {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Object whose {@code toString()} throws an unchecked exception.
     */
    private static final class ExplodingToString {

        @Override
        public String toString() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Custom {@link CharSequence} implementation returning a predefined string.
     */
    private static final class CustomCharSequence implements CharSequence {

        private final String data;

        CustomCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * Subclass of {@link Date} that overrides {@code toString()} to a fixed value.
     */
    private static final class CustomDate extends Date {

        @Override
        public String toString() {
            return "Fri Jan 01 00:00:00 UTC 2021";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations for @Mock fields
        mocks = MockitoAnnotations.openMocks(this);
        // Ensure a fresh mock for each test (Mockito does this automatically)
        reset(mockConverter);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that the mock was not interacted with (the method should ignore the converter)
        verifyNoInteractions(mockConverter);
        // Release Mockito resources
        mocks.close();
    }

    private static Stream<Arguments> simpleInputProvider() {
        return Stream.of(Arguments.of("simple string", "simple string"), Arguments.of(12345, "12345"), Arguments.of("", ""));
    }

    private static Stream<Arguments> variousObjectProvider() {
        return Stream.of(Arguments.of(Boolean.TRUE, "true"), Arguments.of(3.14159, "3.14159"), Arguments.of(new CustomDate(), "Fri Jan 01 00:00:00 UTC 2021"), Arguments.of(new CustomCharSequence("αβγδεζηθ"), "αβγδεζηθ"), Arguments.of(new CustomCharSequence(""), ""));
    }

    @Test
    void toStringBuilder_returnsNullWhenSourceIsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, mockConverter);
        // THEN
        assertNull(result, "Result should be null when source object is null");
    }

    @Test
    void toStringBuilder_wrapsObjectToString() {
        // GIVEN
        Object source = new DummyObject("test-value");
        // WHEN
        StringBuilder result = StringConversions.toStringBuilder(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null for non‑null source");
        assertEquals("DummyObject:test-value", result.toString(), "StringBuilder should contain the source object's toString() value");
    }

    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("simpleInputProvider")
    void toStringBuilder_simpleNonNullInputs(Object from, String expectedContent) {
        StringBuilder sb = StringConversions.toStringBuilder(from, mockConverter);
        assertNotNull(sb, "Result should not be null");
        assertEquals(expectedContent, sb.toString(), "StringBuilder content should match the object's toString() value");
    }

    @Test
    void toStringBuilder_customObjectToString() {
        Object from = new CustomToString("custom representation");
        StringBuilder sb = StringConversions.toStringBuilder(from, mockConverter);
        assertEquals("custom representation", sb.toString());
    }

    @Test
    void toStringBuilder_customObjectToStringReturnsNull_throwsNPE() {
        Object from = new CustomToStringNull();
        assertThrows(NullPointerException.class, () -> StringConversions.toStringBuilder(from, mockConverter), "StringBuilder constructor should throw NPE when toString() returns null");
    }

    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("variousObjectProvider")
    void toStringBuilder_variousObjects(Object from, String expected) {
        StringBuilder sb = StringConversions.toStringBuilder(from, mockConverter);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }

    @Test
    void toStringBuilder_explodingToString_propagatesException() {
        Object from = new ExplodingToString();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toStringBuilder(from, mockConverter));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void toStringBuilder_converterIgnoredEvenIfMisbehaving() {
        // Configure the mock to throw if any method is called.
        // Since Converter's API is unknown, we use a generic Answer that throws.
        doAnswer(invocation -> {
            throw new AssertionError("Converter should not be called");
        }).when(mockConverter).// dummy method – will never be invoked
        toString();
        StringBuilder sb = StringConversions.toStringBuilder("ignore me", mockConverter);
        assertEquals("ignore me", sb.toString());
    }

    @Test
    void toStringBuilder_largeString_isFullyCopied() {
        StringBuilder large = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            large.append('x');
        }
        StringBuilder result = StringConversions.toStringBuilder(large.toString(), mockConverter);
        assertNotNull(result);
        assertEquals(10_000, result.length());
        assertTrue(result.chars().allMatch(ch -> ch == 'x'));
    }

    @Test
    void toStringBuilder_stringBuilderInput_returnsNewInstance() {
        StringBuilder source = new StringBuilder("mutable");
        StringBuilder result = StringConversions.toStringBuilder(source, mockConverter);
        assertNotSame(source, result, "Result should be a new StringBuilder instance");
        assertEquals("mutable", result.toString());
    }

    @Test
    void toStringBuilder_stringBufferInput_isConverted() {
        StringBuffer source = new StringBuffer("buffered");
        StringBuilder result = StringConversions.toStringBuilder(source, mockConverter);
        assertEquals("buffered", result.toString());
    }
}

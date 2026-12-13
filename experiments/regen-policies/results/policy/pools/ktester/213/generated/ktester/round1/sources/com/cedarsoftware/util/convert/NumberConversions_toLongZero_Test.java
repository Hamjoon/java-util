package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.stubbing.Answer;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class NumberConversions_toLongZero_Test {

    @Mock
    private Converter // mock – its behavior is not required for this method
    mockConverter;

    // to close the Mockito session if needed
    private AutoCloseable mocks;

    /**
     * Simple user‑defined class used only for the “custom object” test case.
     */
    static class CustomObject {

        private final String payload = "custom";

        @Override
        public String toString() {
            return "CustomObject";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (the @Mock field above)
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Verify that the Converter mock was never used – the method simply returns a constant
        verifyNoInteractions(mockConverter);
        // Reset mock state for the next test
        reset(mockConverter);
        // Close the Mockito session
        mocks.close();
    }

    private static Stream<Arguments> basicInputs() {
        return Stream.of(Arguments.of(null, "null input"), Arguments.of(123, "numeric input"), Arguments.of("some string", "string input"), Arguments.of(new Object(), "arbitrary object"));
    }

    private static Stream<Arguments> complexInputs() {
        return Stream.of(Arguments.of(new int[] { 1, 2, 3 }, "int array"), Arguments.of(new ArrayList<>(List.of("a", "b")), "ArrayList"), Arguments.of(new HashMap<>(Map.of("k", "v")), "HashMap"), Arguments.of(new CustomObject(), "custom object"));
    }

    @Test
    void returnsZeroWhenSourceIsNull() {
        Long result = NumberConversions.toLongZero(null, mockConverter);
        assertEquals(Long.valueOf(0L), result, "toLongZero should return Long zero for null input");
    }

    @Test
    void returnsZeroWhenSourceIsString() {
        Long result = NumberConversions.toLongZero("12345", mockConverter);
        assertEquals(Long.valueOf(0L), result, "toLongZero should return Long zero for a String input");
    }

    @Test
    void returnsZeroWhenSourceIsNumber() {
        Long result = NumberConversions.toLongZero(9876, mockConverter);
        assertEquals(Long.valueOf(0L), result, "toLongZero should return Long zero for a numeric input");
    }

    @Test
    void returnsZeroWhenSourceIsComplexObject() {
        // any arbitrary object
        Object complex = new Object();
        Long result = NumberConversions.toLongZero(complex, mockConverter);
        assertEquals(Long.valueOf(0L), result, "toLongZero should return Long zero for any object");
    }

    @ParameterizedTest(name = "{index}: toLongZero returns zero for {1}")
    @MethodSource("basicInputs")
    void returnsZeroForVariousInputs(Object from, String description) {
        Long result = NumberConversions.toLongZero(from, mockConverter);
        assertEquals(Long.valueOf(0L), result, "toLongZero should return Long zero for " + description);
        // also verify reference equality with the constant
        assertSame(CommonValues.LONG_ZERO, result, "Returned instance must be the exact CommonValues.LONG_ZERO constant");
    }

    @Test
    void returnsExactConstantWhenBothParametersNull() {
        Long result = NumberConversions.toLongZero(null, null);
        assertSame(CommonValues.LONG_ZERO, result, "Method must return the exact CommonValues.LONG_ZERO instance");
    }

    @Test
    void ignoresThrowingConverter() {
        // A converter that throws on any method call
        Converter throwingConverter = mock(Converter.class, (Answer<Object>) invocation -> {
            throw new RuntimeException("Converter should not be called");
        });
        // No exception should be propagated
        Long result = NumberConversions.toLongZero("anyObject", throwingConverter);
        assertSame(CommonValues.LONG_ZERO, result);
    }

    @Test
    void doesNotInvokeConverterAtAll() {
        Converter recordingConverter = mock(Converter.class);
        Long result = NumberConversions.toLongZero(null, recordingConverter);
        assertSame(CommonValues.LONG_ZERO, result);
        // Verify that no method on the converter was called
        verifyNoInteractions(recordingConverter);
    }

    @Test
    void repeatedCallsReturnSameInstance() {
        Long first = NumberConversions.toLongZero(42, mockConverter);
        Long second = NumberConversions.toLongZero(42, mockConverter);
        assertSame(CommonValues.LONG_ZERO, first);
        assertSame(CommonValues.LONG_ZERO, second);
        assertSame(first, second, "Multiple invocations must return the same Long instance");
    }

    @Test
    void repeatedCallsWithNonNullConverterReturnSameInstance() {
        Long first = NumberConversions.toLongZero("string", mockConverter);
        Long second = NumberConversions.toLongZero("string", mockConverter);
        assertSame(CommonValues.LONG_ZERO, first);
        assertSame(CommonValues.LONG_ZERO, second);
        assertSame(first, second);
    }

    @ParameterizedTest(name = "{index}: toLongZero returns zero for {1}")
    @MethodSource("complexInputs")
    void returnsZeroForComplexObjects(Object from, String description) {
        Long result = NumberConversions.toLongZero(from, mockConverter);
        assertSame(CommonValues.LONG_ZERO, result, "toLongZero should ignore complex input (" + description + ") and return constant");
    }

    @Test
    void concurrentInvocationsAllReceiveSameConstant() throws Exception {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        try {
            List<Callable<Long>> tasks = new ArrayList<>();
            for (int i = 0; i < THREAD_COUNT; i++) {
                tasks.add(() -> NumberConversions.toLongZero(ThreadLocalRandom.current().nextInt(), mockConverter));
            }
            List<Future<Long>> futures = executor.invokeAll(tasks);
            List<Long> results = new ArrayList<>();
            for (Future<Long> f : futures) {
                // will rethrow if task failed
                results.add(f.get());
            }
            // Every result must be the exact same instance
            for (Long value : results) {
                assertSame(CommonValues.LONG_ZERO, value, "Each thread must receive the CommonValues.LONG_ZERO constant");
            }
        } finally {
            executor.shutdownNow();
        }
    }
}
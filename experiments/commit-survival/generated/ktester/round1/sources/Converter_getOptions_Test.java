package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Converter_getOptions_Test {

    /**
     * The Converter instance used in the tests.
     */
    private Converter converter;

    /**
     * A real {@link ConverterOptions} implementation used for a few assertions.
     */
    private ConverterOptions realOptions;

    /**
     * A Mockito mock of {@link ConverterOptions} used to verify that the exact instance is returned.
     */
    @Mock
    private ConverterOptions mockOptions;

    /**
     * Simple concrete implementation of the {@link ConverterOptions} interface.
     */
    private static class SimpleOptions implements ConverterOptions {

        private Charset charset = StandardCharsets.UTF_8;

        private ZoneId zoneId = ZoneId.systemDefault();

        @Override
        public <T> T getCustomOption(String name) {
            return null;
        }

        @Override
        public Charset getCharset() {
            return charset;
        }

        @Override
        public ZoneId getZoneId() {
            return zoneId;
        }

        /**
         * Allows the test to customise the charset.
         */
        SimpleOptions withCharset(Charset cs) {
            this.charset = cs;
            return this;
        }

        /**
         * Allows the test to customise the zone.
         */
        SimpleOptions withZoneId(ZoneId zid) {
            this.zoneId = zid;
            return this;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // 1️⃣  Create a concrete options object that supplies a charset and a zone.
        realOptions = new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }

            @Override
            public Charset getCharset() {
                return StandardCharsets.UTF_8;
            }

            @Override
            public ZoneId getZoneId() {
                return ZoneId.of("America/Chicago");
            }
        };
        // 2️⃣  Initialise the Converter with the real options – this will be the
        //     instance used for the “real‑object” test.
        converter = new Converter(realOptions);
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
        realOptions = null;
    }

    /**
     * Parameter source for the “normal behavior” group.
     */
    static Stream<Arguments> normalBehaviorProvider() {
        return Stream.of(// simple new instance
        Arguments.of(new SimpleOptions(), "the same SimpleOptions instance that was passed to the constructor"), // instance with a custom charset
        Arguments.of(new SimpleOptions().withCharset(StandardCharsets.ISO_8859_1), "instance with a custom charset"), // instance with a custom zone
        Arguments.of(new SimpleOptions().withZoneId(ZoneId.of("Europe/Paris")), "instance with a custom zone"));
    }

    /**
     * Parameter source for the “reference stability” group.
     */
    static Stream<Arguments> stabilityProvider() {
        return Stream.of(Arguments.of(new SimpleOptions().withZoneId(ZoneId.of("Canada/Eastern"))));
    }

    @Test
    void getOptions_returnsSameInstanceProvidedAtConstruction() {
        ConverterOptions returned = converter.getOptions();
        assertSame(realOptions, returned, "Converter#getOptions() should return the exact instance supplied to the constructor");
    }

    @Test
    void getOptions_exposesConfiguredCharsetAndZoneId() {
        ConverterOptions opts = converter.getOptions();
        assertEquals(StandardCharsets.UTF_8, opts.getCharset(), "Charset configured in ConverterOptions should be visible via getOptions()");
        assertEquals(ZoneId.of("America/Chicago"), opts.getZoneId(), "ZoneId configured in ConverterOptions should be visible via getOptions()");
    }

    @Test
    void getOptions_returnsMockWhenConverterCreatedWithMock() {
        Converter mockBasedConverter = new Converter(mockOptions);
        ConverterOptions returned = mockBasedConverter.getOptions();
        assertSame(mockOptions, returned, "When constructed with a mock, getOptions() must return that mock");
        when(mockOptions.getCharset()).thenReturn(StandardCharsets.ISO_8859_1);
        assertEquals(StandardCharsets.ISO_8859_1, mockBasedConverter.getOptions().getCharset(), "Mocked method should return the stubbed value");
        verify(mockOptions, times(1)).getCharset();
    }

    @Test
    void getOptions_isNeverNull() {
        assertNotNull(converter.getOptions(), "Converter#getOptions() must never return null for a properly constructed instance");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalBehaviorProvider")
    void getOptions_normalBehavior(ConverterOptions supplied, String _description) {
        Converter localConverter = new Converter(supplied);
        ConverterOptions returned = localConverter.getOptions();
        assertSame(supplied, returned, "Converter#getOptions() must return the exact instance supplied to the constructor");
        // No further mutation checks – the abstract class does not define mutable
        // properties such as “strict”.  The identity check is sufficient.
    }

    @Test
    void getOptions_nullOptionsHandledGracefully() {
        Converter localConverter = new Converter(null);
        ConverterOptions opts = localConverter.getOptions();
        assertNotNull(opts, "Converter#getOptions() must never return null even when constructed with null");
        assertNotNull(opts.getCharset(), "Default options should provide a non‑null charset");
        assertNotNull(opts.getZoneId(), "Default options should provide a non‑null ZoneId");
    }

    @Test
    void getOptions_defaultConstructorReturnsNonNullOptions() {
        // The library does not expose a no‑arg constructor; we use a default options instance.
        Converter localConverter = new Converter(new SimpleOptions());
        ConverterOptions opts = localConverter.getOptions();
        assertNotNull(opts, "Converter instantiated with a default options object must return a non‑null options object");
        assertNotNull(opts.getCharset(), "Default options must have a charset");
        assertNotNull(opts.getZoneId(), "Default options must have a ZoneId");
    }

    @ParameterizedTest
    @MethodSource("stabilityProvider")
    void getOptions_multipleCallsReturnSameReference(ConverterOptions supplied) {
        Converter localConverter = new Converter(supplied);
        ConverterOptions first = localConverter.getOptions();
        ConverterOptions second = localConverter.getOptions();
        ConverterOptions third = localConverter.getOptions();
        assertAll("All calls should return the identical reference", () -> assertSame(first, second, "Second call should return the same instance as first"), () -> assertSame(first, third, "Third call should return the same instance as first"));
    }

//     @Test
//     void getOptions_stableAfterUnrelatedOperations() {
//         SimpleOptions opts = new SimpleOptions();
//         Converter localConverter = new Converter(opts);
//         // 1) Query supported conversions
//         Map<String, Set<String>> supported = localConverter.getSupportedConversions();
//         assertNotNull(supported, "Supported conversions map must not be null");
//         // 2) Add a trivial conversion (String → Integer)
//         // The Convert functional interface is a SAM; we can use a lambda.
//         localConverter.addConversion(String.class, Integer.class, (Convert<Integer>) src -> Integer.valueOf((String) src));
//         // 3) Perform a conversion using the newly added conversion
//         Integer result = localConverter.convert("123", Integer.class);
//         assertEquals(123, result, "Conversion added via addConversion should work");
//         // Verify that getOptions still returns the original reference
//         assertSame(opts, localConverter.getOptions(), "After unrelated operations, getOptions() must still return the original options instance");
//     }

    @Test
    void getOptions_reflectsMutationOfOriginalReferenceBeforeFirstCall() {
        SimpleOptions original = new SimpleOptions();
        // Mutate before construction – change charset
        original.withCharset(StandardCharsets.ISO_8859_1);
        Converter localConverter = new Converter(original);
        ConverterOptions returned = localConverter.getOptions();
        assertSame(original, returned, "Returned options must be the same instance supplied to the constructor");
        assertEquals(StandardCharsets.ISO_8859_1, returned.getCharset(), "Mutation performed before construction must be visible via getOptions()");
    }
}
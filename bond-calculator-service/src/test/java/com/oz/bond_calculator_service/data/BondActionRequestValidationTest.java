package com.oz.bond_calculator_service.data;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("BondActionRequest Validation Tests")
class BondActionRequestValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            validator = factory.getValidator();
        } catch (RuntimeException e) {
            Assertions.fail(e.getMessage());
        }
    }

    @Test
    @DisplayName("✅ should pass when request is fully valid")
    void shouldPassForFullyValidRequest() {
        var req = new BondActionRequest(
                BigDecimal.ONE,        // initial
                null,                  // monthly (optional)
                BigDecimal.TEN,        // basePrice
                BigDecimal.ONE,        // coupon
                LocalDate.now(),       // issued
                6,                     // interval
                10,                    // couponQt
                LocalDate.now().plusDays(1) // start
        );
        var violations = validator.validate(req);
        assertTrue(violations.isEmpty(),
                () -> "Expected no violations, but got: " + violations);
    }

    @Test
    @DisplayName("❌ should fail with multiple violations when all constraints are broken")
    void shouldFailWithMultipleViolations() {
        var invalidReq = new BondActionRequest(
                null,            // initial (invalid → requires at least one positive)
                null,                  // monthly (invalid → requires at least one positive)
                BigDecimal.ZERO,       // basePrice invalid (zero)
                null,                  // coupon invalid (null)
                null,                  // issued invalid
                0,                     // interval invalid (zero)
                -5,                    // couponQt invalid (negative)
                null                   // start invalid
        );

        var violations = validator.validate(invalidReq);

        // Expecting violations for: initial/monthly, basePrice, coupon, issued, start, interval, couponQt
        assertEquals(7, violations.size());

        var messages = violations.stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.toSet());

        assertTrue(messages.contains("Either 'initial' or 'monthly' should be provided and positive"));
        assertTrue(messages.contains("'basePrice' should be provided and positive"));
        assertTrue(messages.contains("'coupon' should be provided and positive"));
        assertTrue(messages.contains("'issued' date is required"));
        assertTrue(messages.contains("'start' date is required"));
        assertTrue(messages.contains("'interval' must be positive"));
        assertTrue(messages.contains("'couponQt' must be positive"));
    }


    @Nested
    @DisplayName("Base Price validation")
    class BasePriceTests {

        @Test
        @DisplayName("❌ should fail when basePrice is null")
        void shouldFailIfBasePriceIsNull() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, null,
                    BigDecimal.ONE, LocalDate.MIN, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'basePrice' should be provided and positive"::equals));
        }

        @Test
        @DisplayName("❌ should fail when basePrice is zero")
        void shouldFailIfBasePriceIsZero() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ZERO,
                    BigDecimal.ONE, LocalDate.MIN, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'basePrice' should be provided and positive"::equals));
        }

        @Test
        @DisplayName("✅ should pass when basePrice is positive")
        void shouldPassIfBasePriceIsPositive() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.TEN,
                    BigDecimal.ONE, LocalDate.MIN, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }
    }

    @Nested
    @DisplayName("Coupon validation")
    class CouponTests {

        @Test
        @DisplayName("❌ should fail when coupon is null")
        void shouldFailIfCouponIsNull() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                    null, LocalDate.MIN, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'coupon' should be provided and positive"::equals));
        }

        @Test
        @DisplayName("❌ should fail when coupon is zero")
        void shouldFailIfCouponIsZero() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                    BigDecimal.ZERO, LocalDate.MIN, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'coupon' should be provided and positive"::equals));
        }

        @Test
        @DisplayName("✅ should pass when coupon is positive")
        void shouldPassIfCouponIsPositive() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                    BigDecimal.TEN, LocalDate.MIN, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }
    }


    @Nested
    @DisplayName("Issued date validation")
    class IssuedDateTests {

        @Test
        @DisplayName("❌ should fail when issued date is null")
        void shouldFailIfIssuedIsNull() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                    null, 1, 1, LocalDate.MAX);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'issued' date is required"::equals));
        }

        @ParameterizedTest(name = "✅ should pass when issued date is {1}")
        @DisplayName("✅ should pass for valid issued dates")
        @MethodSource("provideValidIssuedDates")
        void shouldPassForValidIssuedDates(BondActionRequest req, String description) {
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }

        private static Stream<Arguments> provideValidIssuedDates() {
            return Stream.of(
                    Arguments.of(buildRequestWithIssued(LocalDate.now()), "today"),
                    Arguments.of(buildRequestWithIssued(LocalDate.of(2000, 1, 1)), "in the past"),
                    Arguments.of(buildRequestWithIssued(LocalDate.now().minusYears(50)), "long ago")
            );
        }

        private static BondActionRequest buildRequestWithIssued(LocalDate issued) {
            return new BondActionRequest(
                    BigDecimal.ONE, BigDecimal.ONE,
                    BigDecimal.ONE, BigDecimal.ONE,
                    issued, 1, 1, LocalDate.MAX
            );
        }
    }

    @Nested
    @DisplayName("Start date validation")
    class StartDateTests {

        @Test
        @DisplayName("❌ should fail when start date is null")
        void shouldFailIfStartIsNull() {
            var req = new BondActionRequest(BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE,
                    LocalDate.MIN, 1, 1, null);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'start' date is required"::equals));
        }

        @ParameterizedTest(name = "✅ should pass when start date is {1}")
        @DisplayName("✅ should pass for valid start dates")
        @MethodSource("provideValidStartDates")
        void shouldPassForValidStartDates(BondActionRequest req, String description) {
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }

        private static Stream<Arguments> provideValidStartDates() {
            return Stream.of(
                    Arguments.of(buildRequestWithStart(LocalDate.now()), "today"),
                    Arguments.of(buildRequestWithStart(LocalDate.now().plusDays(1)), "tomorrow"),
                    Arguments.of(buildRequestWithStart(LocalDate.now().plusYears(10)), "far future")
            );
        }

        private static BondActionRequest buildRequestWithStart(LocalDate start) {
            return new BondActionRequest(
                    BigDecimal.ONE, BigDecimal.ONE,
                    BigDecimal.ONE, BigDecimal.ONE,
                    LocalDate.MIN, 1, 1, start
            );
        }
    }


    @Nested
    @DisplayName("Interval validation")
    class IntervalTests {

        @ParameterizedTest(name = "❌ should fail when {1}")
        @DisplayName("❌ should fail for invalid intervals")
        @MethodSource("provideInvalidPositiveIntervals")
        void shouldFailIfIntervalIsZeroOrNegative(BondActionRequest req, String description) {
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'interval' must be positive"::equals));
        }

        @Test
        @DisplayName("❌ should fail when interval is null")
        void shouldFailIfIntervalIsNull() {
            var req = buildRequestWithInterval(null);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'interval' is required"::equals));
        }

        @ParameterizedTest(name = "✅ should pass when {1}")
        @DisplayName("✅ should pass for valid intervals")
        @MethodSource("provideValidIntervals")
        void shouldPassForValidIntervals(BondActionRequest req, String description) {
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }

        private static Stream<Arguments> provideInvalidPositiveIntervals() {
            return Stream.of(
                    Arguments.of(buildRequestWithInterval(0), "interval is ZERO"),
                    Arguments.of(buildRequestWithInterval(-5), "interval is NEGATIVE")
            );
        }

        private static Stream<Arguments> provideValidIntervals() {
            return Stream.of(
                    Arguments.of(buildRequestWithInterval(1), "interval is ONE"),
                    Arguments.of(buildRequestWithInterval(6), "interval is SIX"),
                    Arguments.of(buildRequestWithInterval(12), "interval is TWELVE"),
                    Arguments.of(buildRequestWithInterval(100), "interval is ONE HUNDRED")
            );
        }

        private static BondActionRequest buildRequestWithInterval(Integer interval) {
            return new BondActionRequest(
                    BigDecimal.ONE, BigDecimal.ONE,
                    BigDecimal.ONE, BigDecimal.ONE,
                    LocalDate.MIN, interval, 1, LocalDate.MAX
            );
        }
    }

    @Nested
    @DisplayName("CouponQt validation")
    class CouponQtTests {

        @ParameterizedTest(name = "❌ should fail when {1}")
        @DisplayName("❌ should fail for invalid couponQt values")
        @MethodSource("provideInvalidPositiveCouponQt")
        void shouldFailIfCouponQtIsZeroOrNegative(BondActionRequest req, String description) {
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'couponQt' must be positive"::equals));
        }

        @Test
        @DisplayName("❌ should fail when couponQt is null")
        void shouldFailIfCouponQtIsNull() {
            var req = buildRequestWithCouponQt(null);
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("'couponQt' is required"::equals));
        }

        @ParameterizedTest(name = "✅ should pass when {1}")
        @DisplayName("✅ should pass for valid couponQt values")
        @MethodSource("provideValidCouponQt")
        void shouldPassForValidCouponQt(BondActionRequest req, String description) {
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }

        private static Stream<Arguments> provideInvalidPositiveCouponQt() {
            return Stream.of(
                    Arguments.of(buildRequestWithCouponQt(0), "couponQt is ZERO"),
                    Arguments.of(buildRequestWithCouponQt(-3), "couponQt is NEGATIVE")
            );
        }

        private static Stream<Arguments> provideValidCouponQt() {
            return Stream.of(
                    Arguments.of(buildRequestWithCouponQt(1), "couponQt is ONE"),
                    Arguments.of(buildRequestWithCouponQt(5), "couponQt is FIVE"),
                    Arguments.of(buildRequestWithCouponQt(10), "couponQt is TEN"),
                    Arguments.of(buildRequestWithCouponQt(100), "couponQt is ONE HUNDRED")
            );
        }

        private static BondActionRequest buildRequestWithCouponQt(Integer couponQt) {
            return new BondActionRequest(
                    BigDecimal.ONE, BigDecimal.ONE,
                    BigDecimal.ONE, BigDecimal.ONE,
                    LocalDate.MIN, 1, couponQt, LocalDate.MAX
            );
        }
    }

    @Nested
    @DisplayName("Initial and Monthly validation")
    class MonthlyAndInitialTests {
        @ParameterizedTest(name = "✅ should pass when {1}")
        @DisplayName("✅ should pass for valid initial/monthly pairs")
        @MethodSource("provideValidInitialMonthlyPairs")
        void shouldPassForValidInitialMonthlyPairs(BondActionRequest req, String testCaseName) {
            var violations = validator.validate(req);
            assertTrue(violations.isEmpty());
        }

        @ParameterizedTest(name = "❌ should fail when {1}")
        @DisplayName("❌ should fail for invalid initial/monthly pairs")
        @MethodSource("provideInvalidInitialMonthlyPairs")
        void shouldFailForInvalidInitialAndMonthlyCombinations(BondActionRequest req, String testCaseName) {
            var violations = validator.validate(req);
            assertEquals(1, violations.size());
            assertTrue(violations.stream().map(ConstraintViolation::getMessage)
                    .anyMatch("Either 'initial' or 'monthly' should be provided and positive"::equals));
        }

        private static Stream<Arguments> provideValidInitialMonthlyPairs() {
            return Stream.of(
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ONE, null),
                            "initial is valid, monthly is null"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(null, BigDecimal.ONE),
                            "initial is null, monthly is valid"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ONE, BigDecimal.ZERO),
                            "initial is valid, monthly is ZERO"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ZERO, BigDecimal.ONE),
                            "initial is ZERO, monthly is valid"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ONE, BigDecimal.ONE),
                            "initial is valid, monthly is valid")
            );
        }

        private static Stream<Arguments> provideInvalidInitialMonthlyPairs() {
            return Stream.of(
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(null, null),
                            "initial is null, monthly is null"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ZERO, null),
                            "initial is ZERO, monthly is null"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(null, BigDecimal.ZERO),
                            "initial is null, monthly is ZERO"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ZERO, BigDecimal.ZERO),
                            "initial is ZERO, monthly is ZERO"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(new BigDecimal(-10), null),
                            "initial is NEGATIVE, monthly is null"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(null, new BigDecimal(-10)),
                            "initial is null, monthly is NEGATIVE"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(new BigDecimal(-10), new BigDecimal(-10)),
                            "initial is NEGATIVE, monthly is NEGATIVE"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(BigDecimal.ONE, new BigDecimal(-10)),
                            "initial is valid, monthly is NEGATIVE"),
                    Arguments.of(buildRequestForInitialAndMonthlyPairs(new BigDecimal(-10), BigDecimal.ONE),
                            "initial is NEGATIVE, monthly is valid")
            );
        }

        private static BondActionRequest buildRequestForInitialAndMonthlyPairs(BigDecimal initial, BigDecimal monthly) {
            return new BondActionRequest(
                    initial,
                    monthly,
                    BigDecimal.ONE,
                    BigDecimal.ONE,
                    LocalDate.MIN,
                    1, 1,
                    LocalDate.MAX
            );
        }
    }
}

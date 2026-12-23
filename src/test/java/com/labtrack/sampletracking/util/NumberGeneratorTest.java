package com.labtrack.sampletracking.util;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class NumberGeneratorTest {
    @ParameterizedTest
    @MethodSource("generators")
    void generatesNumberWithBusinessPrefixTimestampAndHexSuffix(String prefix, Supplier<String> generator) {
        assertThat(generator.get()).matches(prefix + "[0-9]{17}[0-9A-F]{6}");
    }

    static Stream<Arguments> generators() {
        return Stream.of(
                generator("SP", NumberGenerator::generateSpecimenNo),
                generator("OR", NumberGenerator::generateOrderNo),
                generator("EV", NumberGenerator::generateEventNo),
                generator("AL", NumberGenerator::generateAlertNo),
                generator("ND", NumberGenerator::generateNeedNo),
                generator("PT", NumberGenerator::generatePatientNo),
                generator("DR", NumberGenerator::generateDoctorNo),
                generator("OP", NumberGenerator::generateOperatorNo)
        );
    }

    private static Arguments generator(String prefix, Supplier<String> supplier) {
        return Arguments.of(prefix, supplier);
    }
}

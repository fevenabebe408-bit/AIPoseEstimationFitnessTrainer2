package com.sun.aiposeestimationfitnesstrainer.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class BodyMetricsRepositoryTest {

    @Test
    public void calculateBmiConvertsPoundsAndCentimeters() {
        float bmi = BodyMetricsRepository.calculateBmi(165f, 177.8f);

        assertEquals(23.7f, bmi, 0.1f);
    }

    @Test
    public void calculateBmiRejectsMissingOrOutOfRangeMeasurements() {
        assertTrue(Float.isNaN(BodyMetricsRepository.calculateBmi(Float.NaN, 175f)));
        assertTrue(Float.isNaN(BodyMetricsRepository.calculateBmi(165f, 0f)));
    }
}

package com.sun.aiposeestimationfitnesstrainer.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class WorkoutPlanRepositoryTest {

    @Test
    public void programContainsFourWeeksWithScheduledRestDays() {
        assertEquals(28, WorkoutPlanRepository.getProgram().size());

        int restDays = 0;
        for (WorkoutPlanRepository.WorkoutDay day : WorkoutPlanRepository.getProgram()) {
            assertEquals((day.getDayNumber() - 1) / 7 + 1, day.getWeekNumber());
            if (day.getDayNumber() % 5 == 0) {
                assertTrue(day.isRestDay());
                assertEquals(0, day.getExerciseCount());
                restDays++;
            } else {
                assertFalse(day.isRestDay());
            }
        }
        assertEquals(5, restDays);
    }

    @Test
    public void exerciseCountsAndDurationsIncreaseByWeek() {
        assertWorkoutDay(1, 14, 7, 25);
        assertWorkoutDay(8, 14, 8, 28);
        assertWorkoutDay(16, 16, 9, 30);
        assertWorkoutDay(22, 16, 11, 35);
    }

    @Test
    public void getDayRejectsNumbersOutsideThePlan() {
        assertInvalidDay(0);
        assertInvalidDay(29);
    }

    private void assertWorkoutDay(
            int dayNumber, int exerciseCount, int durationMinutes, int durationSeconds) {
        WorkoutPlanRepository.WorkoutDay day = WorkoutPlanRepository.getDay(dayNumber);
        assertEquals(exerciseCount, day.getExerciseCount());
        assertEquals(durationMinutes, day.getDurationMinutes());
        for (WorkoutPlanRepository.ExerciseStep step : day.getExercises()) {
            assertEquals(durationSeconds, step.getDurationSeconds());
            assertTrue(step.getRestSeconds() > 0);
        }
    }

    private void assertInvalidDay(int dayNumber) {
        try {
            WorkoutPlanRepository.getDay(dayNumber);
            fail("Expected an IllegalArgumentException for day " + dayNumber);
        } catch (IllegalArgumentException expected) {
            // Expected for values outside the 28-day plan.
        }
    }
}

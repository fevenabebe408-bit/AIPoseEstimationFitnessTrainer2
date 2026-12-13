package com.sun.aiposeestimationfitnesstrainer.utils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

public class DiscoverWorkoutRepositoryTest {

    @Test
    public void workoutsAreGroupedAndEveryStepHasImageAndTiming() {
        assertEquals(20, DiscoverWorkoutRepository.getWorkouts().size());

        for (DiscoverWorkoutRepository.DiscoverWorkout workout
                : DiscoverWorkoutRepository.getWorkouts()) {
            assertTrue(workout.getExerciseCount() >= 5);
            assertTrue(workout.getDurationMinutes() > 0);
            assertEquals(workout.getId(), DiscoverWorkoutRepository
                    .getWorkout(workout.getId()).getId());
            assertEquals(2, DiscoverWorkoutRepository
                    .getWorkoutsForCategory(workout.getCategoryResource()).size());

            for (int index = 0; index < workout.getExercises().size(); index++) {
                WorkoutPlanRepository.ExerciseStep step = workout.getExercises().get(index);
                assertEquals(index + 1, step.getNumber());
                assertTrue(step.getNameResource() > 0);
                assertTrue(step.getInstructionResource() > 0);
                assertTrue(step.getImageResource() > 0);
                assertEquals(40, step.getDurationSeconds());
                assertEquals(index == workout.getExercises().size() - 1 ? 0 : 10,
                        step.getRestSeconds());
            }
        }
    }

    @Test
    public void workoutListsAreImmutable() {
        try {
            DiscoverWorkoutRepository.getWorkouts().clear();
            fail("Expected the workout catalog to be immutable.");
        } catch (UnsupportedOperationException expected) {
            assertFalse(DiscoverWorkoutRepository.getWorkouts().isEmpty());
        }
    }

    @Test
    public void unknownWorkoutIdsAreRejected() {
        try {
            DiscoverWorkoutRepository.getWorkout(0);
            fail("Expected an IllegalArgumentException for an unknown workout.");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("Unknown"));
        }
    }
}

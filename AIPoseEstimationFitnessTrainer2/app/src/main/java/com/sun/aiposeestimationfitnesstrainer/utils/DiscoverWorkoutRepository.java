package com.sun.aiposeestimationfitnesstrainer.utils;

import com.sun.aiposeestimationfitnesstrainer.R;
import com.sun.aiposeestimationfitnesstrainer.utils.WorkoutPlanRepository.ExerciseStep;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Provides image-led, step-by-step workouts for the Discover screen. */
public final class DiscoverWorkoutRepository {

    private static final int WORK_SECONDS = 40;
    private static final int REST_SECONDS = 10;
    private static final List<DiscoverWorkout> WORKOUTS = buildWorkouts();

    private DiscoverWorkoutRepository() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static List<DiscoverWorkout> getWorkouts() {
        return WORKOUTS;
    }

    public static List<DiscoverWorkout> getWorkoutsForCategory(int categoryResource) {
        List<DiscoverWorkout> matches = new ArrayList<>();
        for (DiscoverWorkout workout : WORKOUTS) {
            if (workout.getCategoryResource() == categoryResource) {
                matches.add(workout);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    public static DiscoverWorkout getWorkout(int workoutId) {
        for (DiscoverWorkout workout : WORKOUTS) {
            if (workout.getId() == workoutId) {
                return workout;
            }
        }
        throw new IllegalArgumentException("Unknown Discover workout ID: " + workoutId);
    }

    private static List<DiscoverWorkout> buildWorkouts() {
        List<DiscoverWorkout> workouts = new ArrayList<>();
        workouts.add(workout(1, R.string.discover_category_hiit, R.string.discover_hiit_belly,
                R.string.discover_hiit_belly_detail, R.drawable.exercise_core,
                highKnees(), jumpingJacks(), mountainClimbers(), squats(), burpees(), plank()));
        workouts.add(workout(2, R.string.discover_category_hiit, R.string.discover_hiit_cardio,
                R.string.discover_hiit_cardio_detail, R.drawable.exercise_high_knees,
                jumpingJacks(), highKnees(), squats(), mountainClimbers(), burpees(), cooldown()));
        workouts.add(workout(3, R.string.discover_category_beginner, R.string.discover_beginner_full,
                R.string.discover_beginner_full_detail, R.drawable.exercise_full_body,
                march(), squats(), reverseLunges(), pushups(), gluteBridges(), cooldown()));
        workouts.add(workout(4, R.string.discover_category_beginner, R.string.discover_beginner_core,
                R.string.discover_beginner_core_detail, R.drawable.exercise_core,
                march(), plank(), bicycleCrunches(), gluteBridges(), birdDog(), cooldown()));
        workouts.add(workout(5, R.string.discover_category_hottest, R.string.discover_full_body_stretch,
                R.string.discover_full_body_stretch_detail, R.drawable.exercise_stretch,
                march(), reverseLunges(), warriorPose(), sideLunges(), birdDog(), cooldown()));
        workouts.add(workout(6, R.string.discover_category_hottest, R.string.discover_ripped_abs,
                R.string.discover_ripped_abs_detail, R.drawable.exercise_core,
                march(), bicycleCrunches(), plank(), mountainClimbers(), gluteBridges(), cooldown()));
        workouts.add(workout(7, R.string.discover_category_burn_fat, R.string.discover_body_burner,
                R.string.discover_body_burner_detail, R.drawable.exercise_plank,
                march(), squats(), highKnees(), reverseLunges(), jumpingJacks(), cooldown()));
        workouts.add(workout(8, R.string.discover_category_burn_fat, R.string.discover_low_impact,
                R.string.discover_low_impact_detail, R.drawable.exercise_lunge,
                march(), squats(), sideLunges(), gluteBridges(), calfRaises(), cooldown()));
        workouts.add(workout(9, R.string.discover_category_stretch, R.string.discover_evening_stretch,
                R.string.discover_evening_stretch_detail, R.drawable.exercise_yoga,
                march(), warriorPose(), sideLunges(), birdDog(), cooldown()));
        workouts.add(workout(10, R.string.discover_category_stretch, R.string.discover_dynamic_warmup,
                R.string.discover_dynamic_warmup_detail, R.drawable.exercise_lunge,
                march(), jumpingJacks(), squats(), reverseLunges(), warriorPose(), cooldown()));
        workouts.add(workout(11, R.string.discover_category_muscle, R.string.discover_lower_body,
                R.string.discover_lower_body_detail, R.drawable.exercise_squat,
                march(), squats(), reverseLunges(), gluteBridges(), calfRaises(), cooldown()));
        workouts.add(workout(12, R.string.discover_category_muscle, R.string.discover_upper_body,
                R.string.discover_upper_body_detail, R.drawable.exercise_pushup,
                march(), pushups(), plank(), birdDog(), pushups(), cooldown()));
        workouts.add(workout(13, R.string.discover_category_killer, R.string.discover_killer_hiit,
                R.string.discover_killer_hiit_detail, R.drawable.exercise_pushup,
                march(), burpees(), highKnees(), pushups(), squats(), cooldown()));
        workouts.add(workout(14, R.string.discover_category_killer, R.string.discover_killer_abs,
                R.string.discover_killer_abs_detail, R.drawable.exercise_plank,
                march(), plank(), bicycleCrunches(), mountainClimbers(), gluteBridges(), cooldown()));
        workouts.add(workout(15, R.string.discover_category_equipment, R.string.discover_dumbbell_arms,
                R.string.discover_dumbbell_arms_detail, R.drawable.exercise_full_body,
                march(), dumbbellCurls(), dumbbellRows(), shoulderPress(), plank(), cooldown()));
        workouts.add(workout(16, R.string.discover_category_equipment, R.string.discover_dumbbell_total,
                R.string.discover_dumbbell_total_detail, R.drawable.exercise_full_body,
                march(), squats(), dumbbellRows(), shoulderPress(), reverseLunges(), cooldown()));
        workouts.add(workout(17, R.string.discover_category_core, R.string.discover_core_stability,
                R.string.discover_core_stability_detail, R.drawable.exercise_core,
                march(), plank(), bicycleCrunches(), gluteBridges(), birdDog(), cooldown()));
        workouts.add(workout(18, R.string.discover_category_core, R.string.discover_core_cardio,
                R.string.discover_core_cardio_detail, R.drawable.exercise_plank,
                march(), mountainClimbers(), plank(), bicycleCrunches(), highKnees(), cooldown()));
        workouts.add(workout(19, R.string.discover_category_chest, R.string.discover_chest_strength,
                R.string.discover_chest_strength_detail, R.drawable.exercise_pushup,
                march(), pushups(), plank(), pushups(), birdDog(), cooldown()));
        workouts.add(workout(20, R.string.discover_category_chest, R.string.discover_pushup_ladder,
                R.string.discover_pushup_ladder_detail, R.drawable.exercise_pushup,
                march(), pushups(), squats(), pushups(), plank(), cooldown()));
        return Collections.unmodifiableList(workouts);
    }

    private static DiscoverWorkout workout(
            int id,
            int categoryResource,
            int titleResource,
            int detailResource,
            int imageResource,
            Movement... movements) {
        List<ExerciseStep> steps = new ArrayList<>(movements.length);
        for (int index = 0; index < movements.length; index++) {
            Movement movement = movements[index];
            steps.add(new ExerciseStep(
                    index + 1,
                    movement.nameResource,
                    movement.instructionResource,
                    movement.imageResource,
                    WORK_SECONDS,
                    index == movements.length - 1 ? 0 : REST_SECONDS));
        }
        return new DiscoverWorkout(
                id,
                categoryResource,
                titleResource,
                detailResource,
                imageResource,
                steps);
    }

    private static Movement march() {
        return movement(R.string.exercise_march, R.string.instruction_march,
                R.drawable.exercise_high_knees);
    }

    private static Movement cooldown() {
        return movement(R.string.exercise_cooldown, R.string.instruction_cooldown,
                R.drawable.exercise_yoga);
    }

    private static Movement squats() {
        return movement(R.string.exercise_squat, R.string.instruction_squat,
                R.drawable.exercise_squat);
    }

    private static Movement reverseLunges() {
        return movement(R.string.exercise_reverse_lunge, R.string.instruction_lunge,
                R.drawable.exercise_lunge);
    }

    private static Movement pushups() {
        return movement(R.string.exercise_pushup, R.string.instruction_pushup,
                R.drawable.exercise_pushup);
    }

    private static Movement gluteBridges() {
        return movement(R.string.exercise_glute_bridge, R.string.instruction_glute_bridge,
                R.drawable.exercise_core);
    }

    private static Movement plank() {
        return movement(R.string.exercise_plank, R.string.instruction_plank,
                R.drawable.exercise_plank);
    }

    private static Movement highKnees() {
        return movement(R.string.exercise_high_knees, R.string.instruction_high_knees,
                R.drawable.exercise_high_knees);
    }

    private static Movement mountainClimbers() {
        return movement(R.string.exercise_mountain_climbers,
                R.string.instruction_mountain_climbers, R.drawable.exercise_plank);
    }

    private static Movement bicycleCrunches() {
        return movement(R.string.exercise_bicycle_crunch, R.string.instruction_bicycle,
                R.drawable.exercise_core);
    }

    private static Movement jumpingJacks() {
        return movement(R.string.exercise_jumping_jacks, R.string.instruction_jumping_jacks,
                R.drawable.exercise_high_knees);
    }

    private static Movement burpees() {
        return movement(R.string.exercise_burpee, R.string.instruction_burpee,
                R.drawable.exercise_pushup);
    }

    private static Movement sideLunges() {
        return movement(R.string.exercise_side_lunge, R.string.instruction_side_lunge,
                R.drawable.exercise_lunge);
    }

    private static Movement calfRaises() {
        return movement(R.string.exercise_calf_raise, R.string.instruction_calf_raise,
                R.drawable.exercise_full_body);
    }

    private static Movement birdDog() {
        return movement(R.string.exercise_superman, R.string.instruction_superman,
                R.drawable.exercise_stretch);
    }

    private static Movement warriorPose() {
        return movement(R.string.exercise_yoga_warrior, R.string.instruction_yoga,
                R.drawable.exercise_yoga);
    }

    private static Movement dumbbellCurls() {
        return movement(R.string.exercise_dumbbell_curl, R.string.instruction_dumbbell_curl,
                R.drawable.exercise_full_body);
    }

    private static Movement dumbbellRows() {
        return movement(R.string.exercise_dumbbell_row, R.string.instruction_dumbbell_row,
                R.drawable.exercise_full_body);
    }

    private static Movement shoulderPress() {
        return movement(R.string.exercise_shoulder_press, R.string.instruction_shoulder_press,
                R.drawable.exercise_full_body);
    }

    private static Movement movement(int nameResource, int instructionResource, int imageResource) {
        return new Movement(nameResource, instructionResource, imageResource);
    }

    public static final class DiscoverWorkout {
        private final int id;
        private final int categoryResource;
        private final int titleResource;
        private final int detailResource;
        private final int imageResource;
        private final List<ExerciseStep> exercises;
        private final int durationMinutes;

        private DiscoverWorkout(
                int id,
                int categoryResource,
                int titleResource,
                int detailResource,
                int imageResource,
                List<ExerciseStep> exercises) {
            this.id = id;
            this.categoryResource = categoryResource;
            this.titleResource = titleResource;
            this.detailResource = detailResource;
            this.imageResource = imageResource;
            this.exercises = Collections.unmodifiableList(new ArrayList<>(exercises));
            int durationSeconds = 0;
            for (ExerciseStep exercise : exercises) {
                durationSeconds += exercise.getDurationSeconds() + exercise.getRestSeconds();
            }
            this.durationMinutes = Math.max(1, (durationSeconds + 59) / 60);
        }

        public int getId() {
            return id;
        }

        public int getCategoryResource() {
            return categoryResource;
        }

        public int getTitleResource() {
            return titleResource;
        }

        public int getDetailResource() {
            return detailResource;
        }

        public int getImageResource() {
            return imageResource;
        }

        public List<ExerciseStep> getExercises() {
            return exercises;
        }

        public int getExerciseCount() {
            return exercises.size();
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }
    }

    private static final class Movement {
        private final int nameResource;
        private final int instructionResource;
        private final int imageResource;

        private Movement(int nameResource, int instructionResource, int imageResource) {
            this.nameResource = nameResource;
            this.instructionResource = instructionResource;
            this.imageResource = imageResource;
        }
    }
}

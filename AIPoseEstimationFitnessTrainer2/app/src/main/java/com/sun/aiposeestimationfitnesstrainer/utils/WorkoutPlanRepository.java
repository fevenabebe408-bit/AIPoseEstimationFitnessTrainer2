package com.sun.aiposeestimationfitnesstrainer.utils;

import com.sun.aiposeestimationfitnesstrainer.R;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Provides the immutable four-week full-body workout plan. */
public final class WorkoutPlanRepository {

    private static final int DAY_COUNT = 28;
    private static final int REST_DAY_INTERVAL = 5;

    private static final ExerciseTemplate WARM_UP = new ExerciseTemplate(
            R.string.exercise_march, R.string.instruction_march, R.drawable.exercise_high_knees);
    private static final ExerciseTemplate COOL_DOWN = new ExerciseTemplate(
            R.string.exercise_cooldown, R.string.instruction_cooldown, R.drawable.exercise_yoga);

    private static final ExerciseTemplate[] MOVEMENTS = {
            new ExerciseTemplate(R.string.exercise_squat, R.string.instruction_squat,
                    R.drawable.exercise_squat),
            new ExerciseTemplate(R.string.exercise_reverse_lunge, R.string.instruction_lunge,
                    R.drawable.exercise_lunge),
            new ExerciseTemplate(R.string.exercise_pushup, R.string.instruction_pushup,
                    R.drawable.exercise_pushup),
            new ExerciseTemplate(R.string.exercise_glute_bridge, R.string.instruction_glute_bridge,
                    R.drawable.exercise_core),
            new ExerciseTemplate(R.string.exercise_plank, R.string.instruction_plank,
                    R.drawable.exercise_plank),
            new ExerciseTemplate(R.string.exercise_high_knees, R.string.instruction_high_knees,
                    R.drawable.exercise_high_knees),
            new ExerciseTemplate(R.string.exercise_mountain_climbers,
                    R.string.instruction_mountain_climbers, R.drawable.exercise_plank),
            new ExerciseTemplate(R.string.exercise_bicycle_crunch, R.string.instruction_bicycle,
                    R.drawable.exercise_core),
            new ExerciseTemplate(R.string.exercise_jumping_jacks,
                    R.string.instruction_jumping_jacks, R.drawable.exercise_high_knees),
            new ExerciseTemplate(R.string.exercise_burpee, R.string.instruction_burpee,
                    R.drawable.exercise_pushup),
            new ExerciseTemplate(R.string.exercise_side_lunge, R.string.instruction_side_lunge,
                    R.drawable.exercise_yoga),
            new ExerciseTemplate(R.string.exercise_calf_raise, R.string.instruction_calf_raise,
                    R.drawable.exercise_full_body),
            new ExerciseTemplate(R.string.exercise_superman, R.string.instruction_superman,
                    R.drawable.exercise_stretch),
            new ExerciseTemplate(R.string.exercise_yoga_warrior, R.string.instruction_yoga,
                    R.drawable.exercise_yoga)
    };

    private static final int[] DAY_THUMBNAILS = {
            R.drawable.exercise_full_body, R.drawable.exercise_lunge, R.drawable.exercise_stretch,
            R.drawable.exercise_pushup, R.drawable.exercise_rest, R.drawable.exercise_yoga,
            R.drawable.exercise_stretch, R.drawable.exercise_lunge, R.drawable.exercise_high_knees,
            R.drawable.exercise_rest, R.drawable.exercise_high_knees, R.drawable.exercise_lunge,
            R.drawable.exercise_pushup, R.drawable.exercise_core, R.drawable.exercise_rest,
            R.drawable.exercise_squat, R.drawable.exercise_yoga, R.drawable.exercise_plank,
            R.drawable.exercise_stretch, R.drawable.exercise_rest, R.drawable.exercise_yoga,
            R.drawable.exercise_full_body, R.drawable.exercise_squat, R.drawable.exercise_core,
            R.drawable.exercise_rest, R.drawable.exercise_high_knees, R.drawable.exercise_plank,
            R.drawable.exercise_full_body
    };

    private static final List<WorkoutDay> PROGRAM = buildProgram();

    private WorkoutPlanRepository() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated.");
    }

    public static List<WorkoutDay> getProgram() {
        return PROGRAM;
    }

    public static WorkoutDay getDay(int dayNumber) {
        if (dayNumber < 1 || dayNumber > DAY_COUNT) {
            throw new IllegalArgumentException("dayNumber must be between 1 and 28.");
        }
        return PROGRAM.get(dayNumber - 1);
    }

    private static List<WorkoutDay> buildProgram() {
        List<WorkoutDay> days = new ArrayList<>(DAY_COUNT);
        for (int dayNumber = 1; dayNumber <= DAY_COUNT; dayNumber++) {
            int weekNumber = ((dayNumber - 1) / 7) + 1;
            boolean restDay = dayNumber % REST_DAY_INTERVAL == 0;
            int exerciseCount = weekNumber < 3 ? 14 : 16;
            int workSeconds = getWorkSeconds(weekNumber);
            int restSeconds = weekNumber == 4 ? 5 : 4;
            List<ExerciseStep> steps = restDay
                    ? Collections.emptyList()
                    : buildSteps(dayNumber, exerciseCount, workSeconds, restSeconds);
            int minutes = restDay ? 0 : getDurationMinutes(steps);

            days.add(new WorkoutDay(
                    dayNumber,
                    weekNumber,
                    restDay,
                    minutes,
                    steps,
                    DAY_THUMBNAILS[dayNumber - 1],
                    getWeekSubtitleResource(weekNumber)));
        }
        return Collections.unmodifiableList(days);
    }

    private static List<ExerciseStep> buildSteps(
            int dayNumber, int exerciseCount, int workSeconds, int restSeconds) {
        List<ExerciseStep> steps = new ArrayList<>(exerciseCount);
        for (int index = 0; index < exerciseCount; index++) {
            ExerciseTemplate template;
            if (index == 0) {
                template = WARM_UP;
            } else if (index == exerciseCount - 1) {
                template = COOL_DOWN;
            } else {
                int movementIndex = (dayNumber * 3 + index - 1) % MOVEMENTS.length;
                template = MOVEMENTS[movementIndex];
            }
            steps.add(new ExerciseStep(
                    index + 1,
                    template.nameResource,
                    template.instructionResource,
                    template.imageResource,
                    workSeconds,
                    restSeconds));
        }
        return Collections.unmodifiableList(steps);
    }

    private static int getWorkSeconds(int weekNumber) {
        if (weekNumber == 1) {
            return 25;
        }
        if (weekNumber == 2) {
            return 28;
        }
        if (weekNumber == 3) {
            return 30;
        }
        return 35;
    }

    private static int getDurationMinutes(List<ExerciseStep> steps) {
        int seconds = 0;
        for (ExerciseStep step : steps) {
            seconds += step.getDurationSeconds();
            if (step.getNumber() < steps.size()) {
                seconds += step.getRestSeconds();
            }
        }
        return (seconds + 59) / 60;
    }

    private static int getWeekSubtitleResource(int weekNumber) {
        if (weekNumber == 1) {
            return R.string.week_1_subtitle;
        }
        if (weekNumber == 2) {
            return R.string.week_2_subtitle;
        }
        if (weekNumber == 3) {
            return R.string.week_3_subtitle;
        }
        return R.string.week_4_subtitle;
    }

    public static final class WorkoutDay {
        private final int dayNumber;
        private final int weekNumber;
        private final boolean restDay;
        private final int durationMinutes;
        private final List<ExerciseStep> exercises;
        private final int thumbnailResource;
        private final int weekSubtitleResource;

        private WorkoutDay(
                int dayNumber,
                int weekNumber,
                boolean restDay,
                int durationMinutes,
                List<ExerciseStep> exercises,
                int thumbnailResource,
                int weekSubtitleResource) {
            this.dayNumber = dayNumber;
            this.weekNumber = weekNumber;
            this.restDay = restDay;
            this.durationMinutes = durationMinutes;
            this.exercises = exercises;
            this.thumbnailResource = thumbnailResource;
            this.weekSubtitleResource = weekSubtitleResource;
        }

        public int getDayNumber() {
            return dayNumber;
        }

        public int getWeekNumber() {
            return weekNumber;
        }

        public boolean isRestDay() {
            return restDay;
        }

        public int getDurationMinutes() {
            return durationMinutes;
        }

        public int getExerciseCount() {
            return exercises.size();
        }

        public List<ExerciseStep> getExercises() {
            return exercises;
        }

        public int getThumbnailResource() {
            return thumbnailResource;
        }

        public int getWeekTitleResource() {
            return R.string.week_title_format;
        }

        public int getWeekSubtitleResource() {
            return weekSubtitleResource;
        }
    }

    public static final class ExerciseStep {
        private final int number;
        private final int nameResource;
        private final int instructionResource;
        private final int imageResource;
        private final int durationSeconds;
        private final int restSeconds;

        public ExerciseStep(
                int number,
                int nameResource,
                int instructionResource,
                int imageResource,
                int durationSeconds,
                int restSeconds) {
            if (number < 1 || nameResource <= 0 || instructionResource <= 0
                    || imageResource <= 0 || durationSeconds < 1 || restSeconds < 0) {
                throw new IllegalArgumentException("Invalid exercise step values.");
            }
            this.number = number;
            this.nameResource = nameResource;
            this.instructionResource = instructionResource;
            this.imageResource = imageResource;
            this.durationSeconds = durationSeconds;
            this.restSeconds = restSeconds;
        }

        public int getNumber() {
            return number;
        }

        public int getNameResource() {
            return nameResource;
        }

        public int getInstructionResource() {
            return instructionResource;
        }

        public int getImageResource() {
            return imageResource;
        }

        public int getDurationSeconds() {
            return durationSeconds;
        }

        public int getRestSeconds() {
            return restSeconds;
        }
    }

    private static final class ExerciseTemplate {
        private final int nameResource;
        private final int instructionResource;
        private final int imageResource;

        private ExerciseTemplate(int nameResource, int instructionResource, int imageResource) {
            this.nameResource = nameResource;
            this.instructionResource = instructionResource;
            this.imageResource = imageResource;
        }
    }
}

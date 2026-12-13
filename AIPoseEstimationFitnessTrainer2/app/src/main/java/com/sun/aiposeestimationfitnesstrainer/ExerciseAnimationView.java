package com.sun.aiposeestimationfitnesstrainer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public final class ExerciseAnimationView extends View {

    private static final float DESIGN_WIDTH = 320f;
    private static final float DESIGN_HEIGHT = 240f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private String movement = "";
    private float progress;

    public ExerciseAnimationView(Context context) {
        super(context);
    }

    public ExerciseAnimationView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setMovement(String movement) {
        this.movement = movement == null ? "" : movement;
        invalidate();
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0f, Math.min(1f, progress));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (getWidth() <= 0 || getHeight() <= 0) {
            return;
        }

        canvas.save();
        float scale = Math.min(getWidth() / DESIGN_WIDTH, getHeight() / DESIGN_HEIGHT);
        canvas.translate(
                (getWidth() - DESIGN_WIDTH * scale) / 2f,
                (getHeight() - DESIGN_HEIGHT * scale) / 2f);
        canvas.scale(scale, scale);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(25, 28, 48));
        canvas.drawRoundRect(new RectF(0, 0, DESIGN_WIDTH, DESIGN_HEIGHT), 20, 20, paint);
        paint.setColor(Color.rgb(57, 63, 91));
        paint.setStrokeWidth(2f);
        canvas.drawLine(28, 210, 292, 210, paint);
        paint.setColor(Color.rgb(120, 232, 175));
        canvas.drawRoundRect(new RectF(24, 220, 296, 224), 2, 2, paint);
        paint.setColor(Color.rgb(83, 219, 148));
        canvas.drawRoundRect(
                new RectF(24, 220, 24 + 272 * progress, 224), 2, 2, paint);

        float cycle = progress * 3f;
        float phase = cycle - (float) Math.floor(cycle);
        if (progress >= 1f) {
            phase = 0f;
        }
        Pose pose = createPose(phase);
        drawPose(canvas, pose);
        canvas.restore();
    }

    private Pose createPose(float phase) {
        Pose pose = Pose.standing();
        float wave = (float) (0.5 - 0.5 * Math.cos(phase * Math.PI * 2));
        float alternation = (float) Math.sin(phase * Math.PI * 2);

        if (movement.contains("jumping_jacks")) {
            pose.elbowLeft.set(133 - 32 * wave, 87 - 28 * wave);
            pose.wristLeft.set(123 - 62 * wave, 76 - 55 * wave);
            pose.elbowRight.set(187 + 32 * wave, 87 - 28 * wave);
            pose.wristRight.set(197 + 62 * wave, 76 - 55 * wave);
            pose.kneeLeft.set(145 - 20 * wave, 169);
            pose.ankleLeft.set(140 - 37 * wave, 210);
            pose.kneeRight.set(175 + 20 * wave, 169);
            pose.ankleRight.set(180 + 37 * wave, 210);
        } else if (isFloorExercise()) {
            setFloorPose(pose, phase, wave, alternation);
        } else {
            setStandingPose(pose, phase, wave, alternation);
        }

        return pose;
    }

    private boolean isFloorExercise() {
        return movement.contains("pushup")
                || movement.contains("plank")
                || movement.contains("mountain_climbers")
                || movement.contains("glute_bridge")
                || movement.contains("bicycle_crunch")
                || movement.contains("superman")
                || movement.contains("burpee");
    }

    private void setStandingPose(Pose pose, float phase, float wave, float alternation) {
        if (movement.contains("squat")) {
            pose.shoulder.set(160 + 8 * wave, 82 + 10 * wave);
            pose.hip.set(160, 132 + 24 * wave);
            pose.elbowLeft.set(132, 100 + 10 * wave);
            pose.wristLeft.set(127, 124 + 10 * wave);
            pose.elbowRight.set(188, 100 + 10 * wave);
            pose.wristRight.set(193, 124 + 10 * wave);
            pose.kneeLeft.set(145 - 12 * wave, 169 + 18 * wave);
            pose.ankleLeft.set(140 - 12 * wave, 210);
            pose.kneeRight.set(175 + 12 * wave, 169 + 18 * wave);
            pose.ankleRight.set(180 + 12 * wave, 210);
        } else if (movement.contains("lunge")) {
            boolean sideLunge = movement.contains("side_lunge");
            float bend = 0.5f + 0.5f * (float) Math.sin(phase * Math.PI * 2);
            pose.hip.set(160 + (sideLunge ? 12 : 0) * bend, 132 + 8 * bend);
            pose.kneeLeft.set(145 - 18 * bend, 169 + 10 * bend);
            pose.ankleLeft.set(140 - (sideLunge ? 25 : 8) * bend, 210);
            pose.kneeRight.set(175 + 18 * bend, 169 + 10 * bend);
            pose.ankleRight.set(180 + (sideLunge ? 25 : 8) * bend, 210);
            pose.elbowLeft.set(125, 88);
            pose.wristLeft.set(105, 88);
            pose.elbowRight.set(195, 88);
            pose.wristRight.set(215, 88);
        } else if (movement.contains("high_knees") || movement.contains("march")) {
            float liftLeft = Math.max(0f, alternation) * 32;
            float liftRight = Math.max(0f, -alternation) * 32;
            pose.kneeLeft.set(143, 169 - liftLeft);
            pose.ankleLeft.set(140, 210 - liftLeft);
            pose.kneeRight.set(177, 169 - liftRight);
            pose.ankleRight.set(180, 210 - liftRight);
            pose.elbowLeft.set(132 + 10 * alternation, 97);
            pose.wristLeft.set(126 + 16 * alternation, 119);
            pose.elbowRight.set(188 - 10 * alternation, 97);
            pose.wristRight.set(194 - 16 * alternation, 119);
        } else if (movement.contains("shoulder_press")) {
            pose.elbowLeft.set(130, 77 - 22 * wave);
            pose.wristLeft.set(128, 52 - 30 * wave);
            pose.elbowRight.set(190, 77 - 22 * wave);
            pose.wristRight.set(192, 52 - 30 * wave);
        } else if (movement.contains("dumbbell_curl")) {
            pose.elbowLeft.set(128, 105);
            pose.wristLeft.set(125, 124 - 27 * wave);
            pose.elbowRight.set(192, 105);
            pose.wristRight.set(195, 124 - 27 * wave);
        } else if (movement.contains("dumbbell_row")) {
            pose.shoulder.set(160, 92);
            pose.hip.set(160, 140);
            pose.elbowLeft.set(133, 112 - 18 * wave);
            pose.wristLeft.set(126, 128 - 18 * wave);
            pose.elbowRight.set(187, 112 - 18 * wave);
            pose.wristRight.set(194, 128 - 18 * wave);
        } else if (movement.contains("yoga_warrior")) {
            pose.elbowLeft.set(126, 82);
            pose.wristLeft.set(94, 82);
            pose.elbowRight.set(194, 82);
            pose.wristRight.set(226, 82);
            pose.kneeLeft.set(137, 176);
            pose.kneeRight.set(181, 167);
        } else if (movement.contains("calf_raise")) {
            float lift = 7 * wave;
            pose.head.offset(0, -lift);
            pose.shoulder.offset(0, -lift);
            pose.hip.offset(0, -lift);
            pose.kneeLeft.offset(0, -lift);
            pose.kneeRight.offset(0, -lift);
            pose.ankleLeft.offset(0, -lift);
            pose.ankleRight.offset(0, -lift);
        } else {
            float breathe = movement.contains("cooldown") ? 2 * wave : 2 * alternation;
            pose.shoulder.offset(0, breathe);
            pose.head.offset(0, breathe);
            pose.elbowLeft.set(133, 93);
            pose.wristLeft.set(128, 108);
            pose.elbowRight.set(187, 93);
            pose.wristRight.set(192, 108);
        }
    }

    private void setFloorPose(Pose pose, float phase, float wave, float alternation) {
        if (movement.contains("glute_bridge")) {
            pose.head.set(78, 177);
            pose.shoulder.set(105, 180);
            pose.hip.set(163, 183 - 34 * wave);
            pose.elbowLeft.set(103, 195);
            pose.wristLeft.set(128, 200);
            pose.elbowRight.set(103, 201);
            pose.wristRight.set(128, 205);
            pose.kneeLeft.set(197, 158 - 15 * wave);
            pose.ankleLeft.set(221, 193);
            pose.kneeRight.set(208, 158 - 15 * wave);
            pose.ankleRight.set(234, 193);
            return;
        }
        if (movement.contains("bicycle_crunch")) {
            pose.head.set(91, 156 - 9 * wave);
            pose.shoulder.set(116, 164 - 9 * wave);
            pose.hip.set(172, 181);
            pose.elbowLeft.set(91, 143);
            pose.wristLeft.set(105, 141);
            pose.elbowRight.set(109, 141);
            pose.wristRight.set(123, 145);
            pose.kneeLeft.set(198 + 22 * alternation, 155 - 12 * wave);
            pose.ankleLeft.set(236 + 22 * alternation, 147 - 16 * wave);
            pose.kneeRight.set(199 - 22 * alternation, 187);
            pose.ankleRight.set(244 - 22 * alternation, 195);
            return;
        }
        if (movement.contains("superman")) {
            pose.head.set(112, 121);
            pose.shoulder.set(138, 126);
            pose.hip.set(190, 151);
            pose.elbowLeft.set(118, 108);
            pose.wristLeft.set(95, 98);
            pose.elbowRight.set(162, 111);
            pose.wristRight.set(177, 95 - 12 * wave);
            pose.kneeLeft.set(206, 166);
            pose.ankleLeft.set(232, 177);
            pose.kneeRight.set(221, 148);
            pose.ankleRight.set(255, 143 - 12 * wave);
            return;
        }

        pose.head.set(76, 106);
        pose.shoulder.set(105, 113);
        pose.hip.set(180, 121 + (movement.contains("burpee") ? 12 * wave : 0));
        pose.elbowLeft.set(112, 139);
        pose.wristLeft.set(103, 164);
        pose.elbowRight.set(139, 138);
        pose.wristRight.set(146, 164);
        pose.kneeLeft.set(207, 142 - 25 * Math.max(0f, alternation));
        pose.ankleLeft.set(241, 150 - 30 * Math.max(0f, alternation));
        pose.kneeRight.set(210, 143 - 25 * Math.max(0f, -alternation));
        pose.ankleRight.set(247, 151 - 30 * Math.max(0f, -alternation));
        if (movement.contains("burpee")) {
            pose.head.set(104, 87 - 30 * wave);
            pose.shoulder.set(130, 96 - 26 * wave);
            pose.hip.set(181, 119 - 20 * wave);
            pose.elbowLeft.set(120, 125 - 24 * wave);
            pose.wristLeft.set(107, 151 - 32 * wave);
            pose.elbowRight.set(148, 122 - 24 * wave);
            pose.wristRight.set(158, 149 - 32 * wave);
        }
    }

    private void drawPose(Canvas canvas, Pose pose) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStrokeWidth(13f);
        paint.setColor(Color.rgb(103, 226, 166));

        drawSegment(canvas, pose.shoulder, pose.hip);
        drawSegment(canvas, pose.shoulder, pose.elbowLeft);
        drawSegment(canvas, pose.elbowLeft, pose.wristLeft);
        drawSegment(canvas, pose.shoulder, pose.elbowRight);
        drawSegment(canvas, pose.elbowRight, pose.wristRight);
        drawSegment(canvas, pose.hip, pose.kneeLeft);
        drawSegment(canvas, pose.kneeLeft, pose.ankleLeft);
        drawSegment(canvas, pose.hip, pose.kneeRight);
        drawSegment(canvas, pose.kneeRight, pose.ankleRight);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(245, 196, 132));
        canvas.drawCircle(pose.head.x, pose.head.y, 15, paint);
        paint.setColor(Color.rgb(103, 226, 166));
        drawJoint(canvas, pose.shoulder);
        drawJoint(canvas, pose.elbowLeft);
        drawJoint(canvas, pose.wristLeft);
        drawJoint(canvas, pose.elbowRight);
        drawJoint(canvas, pose.wristRight);
        drawJoint(canvas, pose.hip);
        drawJoint(canvas, pose.kneeLeft);
        drawJoint(canvas, pose.kneeRight);
    }

    private void drawSegment(Canvas canvas, android.graphics.PointF start, android.graphics.PointF end) {
        canvas.drawLine(start.x, start.y, end.x, end.y, paint);
    }

    private void drawJoint(Canvas canvas, android.graphics.PointF point) {
        canvas.drawCircle(point.x, point.y, 6, paint);
    }

    private static final class Pose {
        private final android.graphics.PointF head = new android.graphics.PointF();
        private final android.graphics.PointF shoulder = new android.graphics.PointF();
        private final android.graphics.PointF elbowLeft = new android.graphics.PointF();
        private final android.graphics.PointF wristLeft = new android.graphics.PointF();
        private final android.graphics.PointF elbowRight = new android.graphics.PointF();
        private final android.graphics.PointF wristRight = new android.graphics.PointF();
        private final android.graphics.PointF hip = new android.graphics.PointF();
        private final android.graphics.PointF kneeLeft = new android.graphics.PointF();
        private final android.graphics.PointF ankleLeft = new android.graphics.PointF();
        private final android.graphics.PointF kneeRight = new android.graphics.PointF();
        private final android.graphics.PointF ankleRight = new android.graphics.PointF();

        private static Pose standing() {
            Pose pose = new Pose();
            pose.head.set(160, 51);
            pose.shoulder.set(160, 82);
            pose.elbowLeft.set(132, 100);
            pose.wristLeft.set(127, 124);
            pose.elbowRight.set(188, 100);
            pose.wristRight.set(193, 124);
            pose.hip.set(160, 132);
            pose.kneeLeft.set(145, 169);
            pose.ankleLeft.set(140, 210);
            pose.kneeRight.set(175, 169);
            pose.ankleRight.set(180, 210);
            return pose;
        }
    }
}

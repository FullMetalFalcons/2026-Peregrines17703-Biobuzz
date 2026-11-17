package org.firstinspires.ftc.teamcode.purple;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.curves.Curve;

public class Route {
    private Pose startPose;
    private Pose controlPoint;
    private Pose endPose;
    boolean isCurve;

    public Route(Pose startPose, Pose endPose) {
        this.isCurve = false;
        this.startPose = startPose;
        this.endPose = endPose;
    }

    public Route(Pose startPose, Pose controlPoint, Pose endPose) {
        this.isCurve = true;
        this.startPose = startPose;
        this.controlPoint = controlPoint;
        this.endPose = endPose;
    }

    public Path getPath() {
        if (isCurve) {
            return curve(startPose, controlPoint, endPose).linear(startPose, endPose);
        }
        else {
            return line(startPose, endPose).linear(startPose, endPose);
        }
    }

    public Path getReversePath() {
        if (isCurve) {
            return curve(endPose, controlPoint, startPose).linear(endPose, startPose);
        }
        else {
            return line(endPose, startPose).linear(endPose, startPose);
        }
    }

    public Pose getEndPose() {
        return endPose;
    }
}

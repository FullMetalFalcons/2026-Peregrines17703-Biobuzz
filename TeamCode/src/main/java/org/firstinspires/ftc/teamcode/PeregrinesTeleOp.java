package org.firstinspires.ftc.teamcode;

//import com.bylazar.configurables.annotations.Configurable;

import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.paths.interpolator.Interpolator.linear;

@TeleOp (name = "Comp TeleOp")
public class PeregrinesTeleOp extends OpMode {
    Follower follower;

    //public static PIDFCoefficients headingPIDFCoefficients = new PIDFCoefficients(0,0,0,0);
    double[] stepSizes = {1.0, 0.1, 0.01, 0.001, 0.0001};
    int stepIndex;

    Turret bobGammons = new Turret();

    double targetHeading;
    double targetDistance;
    HeadingPIDF headingPIDF;

    Boolean isBlue;
    boolean isSixSeven;
    Point tar;
    public Point RightHive = new Point(58, 58);
    public Point LeftHive = new Point(58, 85);

    public static double heading_p = 0.026,
            heading_d = 0.0025,
            heading_f = 0.003;

    Boolean isFieldCentric;
    DrivePowers powers;
    Pose stephenPose;
    Pose shootPose;
    Point wyattMunster;

    double headingPower;
    HeadingPIDF heading_PIDF;
    boolean autoAlignToggle = true;

    PeregrineSystem maxBernard = new PeregrineSystem();

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(PeregrineAutonomous.lastPose);
        maxBernard.init(hardwareMap);

        stephenPose = follower.pose();

        isSixSeven = false;

        wyattMunster = new Point(stephenPose.x(), stephenPose.y(), stephenPose.heading());

        isFieldCentric = false;

        bobGammons.init(hardwareMap, wyattMunster);

        heading_PIDF = new HeadingPIDF(heading_p, 0, heading_d, heading_f);

        isBlue = PeregrineAutonomous.isBlueTeam;

        //PIDFController headingPIDF = new PIDFController(0.01, 0, 0.001, 0.05); // TODO toon ts
    }

    @Override
    public void loop() {

        follower.update();

        /*
        if (gamepad1.yWasPressed()) {
            stepIndex = (stepIndex +1) % stepSizes.length;
        }
        if (gamepad1.dpadUpWasPressed()) {
            heading_p += stepSizes[stepIndex];
            //KestrelLauncherNoTurret.launcher_f += stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()) {
            heading_p -= stepSizes[stepIndex];
            //KestrelLauncherNoTurret.launcher_f -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed()) {
            heading_d += stepSizes[stepIndex];
            //KestrelLauncherNoTurret.launcher_p += stepSizes[stepIndex];
        }
        if (gamepad1.dpadLeftWasPressed()) {
            heading_d -= stepSizes[stepIndex];
            //KestrelLauncherNoTurret.launcher_p -= stepSizes[stepIndex];
        }
        */

        if (gamepad1.dpadUpWasPressed()) {
            PeregrineSystem.targetVelocity += 25;
        }
        if (gamepad1.dpadDownWasPressed()) {
            PeregrineSystem.targetVelocity -= 25;
         }


        if (stephenPose.y() >= 75) {
            tar = RightHive;
        }
        else if (stephenPose.y() < 75) {
            tar = LeftHive;
        }
        else { tar = LeftHive; }

        targetDistance = Math.hypot(tar.getX() - stephenPose.x(), tar.getY() - stephenPose.y());
        //targetHeading = Math.toDegrees(Math.atan2(tar.getY() - follower.pose().y(), tar.getX() - follower.pose().x()));

        if (follower.pose().y() >= 75) {
            targetHeading = 270;
        }
        if (follower.pose().y() < 75) {
            targetHeading = 90;
        }

        if (follower.pose().x() >= 50 && follower.pose().x() <= 65) {
            PeregrineSystem.lightColor = 0.425;
        }
        else {
            PeregrineSystem.lightColor = 0.7;
        }

        // DRIVING
        if (gamepad2.right_trigger >= 0.2) {
            maxBernard.autoAlign = true;
            maxBernard.setLauncher(1.0);
        }
        else if (gamepad2.left_trigger >= 0.2) {
            maxBernard.autoAlign = false;
            maxBernard.setLauncher(-1.0);
            isSixSeven = false;
        }
        else {
            maxBernard.autoAlign = false;
            maxBernard.setLauncher(0);
            isSixSeven = false;
        }

        if (gamepad2.left_bumper) {
            maxBernard.setIntake(1);
        }
        else if (gamepad2.right_bumper) {
            maxBernard.setIntake(-1);
        }
        else {
            maxBernard.setIntake(0);
        }

        if (gamepad2.backWasPressed() || gamepad1.backWasPressed()) {
            // autoAlignToggle = !autoAlignToggle;
            isFieldCentric = !isFieldCentric;
        }
        if (gamepad2.dpadUpWasPressed()) {
            autoAlignToggle = !autoAlignToggle;
        }

        if (gamepad2.aWasPressed() || gamepad1.aWasPressed()) {
            maxBernard.isMatchLoaderActive = !maxBernard.isMatchLoaderActive;
        }

        headingPower = gamepad1.right_stick_x;

        if (!autoAlignToggle) {
            maxBernard.autoAlign = false;
        }

         if (isFieldCentric) {
            powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    maxBernard.autoAlign ? heading_PIDF.calculate(PeregrineSystem.determineRotationDirection(Math.toDegrees(stephenPose.heading()), targetHeading)) : headingPower,
                    follower.pose().heading()
            );
        }
        else if (!isFieldCentric) {
            follower.manual(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    maxBernard.autoAlign ? heading_PIDF.calculate(PeregrineSystem.determineRotationDirection(Math.toDegrees(stephenPose.heading()), targetHeading)) : -gamepad1.right_stick_x
            );
        }

        /*
        if (gamepad1.dpadUpWasPressed()) {
            PeregrineSystem.launcher_f *= 10;
        }
        if (gamepad1.dpadDownWasPressed()) {
            PeregrineSystem.launcher_f /= 10;
        }

        heading_PIDF.setCoefficients(new PIDFCoefficients(heading_p, 0, heading_d, heading_f));
        */



        // TELEMETRY
        telemetry.addData("X", stephenPose.x());
        telemetry.addData("Y", stephenPose.y());
        telemetry.addData("Field Centric", isFieldCentric);
        telemetry.addData("Heading", Math.toDegrees(stephenPose.heading()));
        telemetry.addData("wanted heading", targetHeading);
        telemetry.addData("Matchloader Active: ", maxBernard.isMatchLoaderActive);
        telemetry.addData("distance", targetDistance);
        telemetry.addData("velocity", PeregrineSystem.currentVelocity);
        /* telemetry.addData("stepSize", "%.4f (X/Y)", stepSizes[stepIndex]);
        //telemetry.addData("P", "%.4f (Dpad U/D)", KestrelLauncherNoTurret.launcher_p);
        //telemetry.addData("F","%.4f (Dpad L/R)", KestrelLauncherNoTurret.launcher_f);
        telemetry.addData("P", "%.4f (Dpad U/D)", heading_p);
        telemetry.addData("D","%.4f (Dpad L/R)", heading_d);
        telemetry.addData("F", "%.4f (Dpad U/D)", heading_f);
        telemetry.addData("pidf", "%.4f, %.4f,%.4f,%.4f",heading_PIDF.kP, heading_PIDF.kI,heading_PIDF.kD,heading_PIDF.kF); */
        telemetry.addLine();

        // UPDATE
        if (isFieldCentric) {
            ManualDrive.driveOrHold(follower, powers);
        }
        stephenPose = follower.pose();
        maxBernard.update(targetDistance);
        wyattMunster.update(stephenPose.x(), stephenPose.y(), Math.toDegrees(stephenPose.heading()));

        telemetry.update();

    }

    // Any additional methods go here

}
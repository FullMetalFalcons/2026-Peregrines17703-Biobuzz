package org.firstinspires.ftc.teamcode;

//import com.bylazar.configurables.annotations.Configurable;

import com.pedropathing.drivetrain.DrivePowers;
//import com.pedropathing.follower.Follower;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.paths.interpolator.Interpolator.linear;

@TeleOp (name = "Comp TeleOp")
public class PeregrinesTeleOp extends OpMode {
    Follower follower;
    Pose stephenPose;
    Point robotPoint, tar;
    double targetHeading, targetDistance, headingPower;
    boolean isBlue, isFieldCentric;
    public Point RightHive = new Point(58, 58);
    public Point LeftHive = new Point(58, 85);
    DrivePowers powers;

    PeregrineLauncher Launcher = new PeregrineLauncher();
    MaxTurret maxTurret = new MaxTurret();

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(PeregrineAutonomous.lastPose);

        stephenPose = follower.pose();

        robotPoint = new Point(stephenPose.x(), stephenPose.y(), stephenPose.heading());

        Launcher.init(hardwareMap, robotPoint);

        isFieldCentric = false;

        isBlue = PeregrineAutonomous.isBlueTeam;
        maxTurret.init(hardwareMap);
    }

    @Override
    public void loop() {
        /* ================
         *  UPDATE POSES
         =============== */

        follower.update();
        stephenPose = follower.pose();
        robotPoint.update(follower.pose().x(), follower.pose().y(), follower.pose().heading());

        /* ====================
         * ADJUST VELOCITY CODE
         =====================*/

        if (gamepad2.dpadUpWasPressed()) {
            Launcher.yIntercept += 25;
        }
        if (gamepad2.dpadDownWasPressed()) {
            Launcher.yIntercept -= 25;
         }

        targetDistance = Math.hypot(tar.getX() - stephenPose.x(), tar.getY() - stephenPose.y());


        /* ===================
         *  LIGHT COLOR CODE
         ================== */

        if (follower.pose().x() >= 46 && follower.pose().x() <= 70) {
            Launcher.lightColor = 0.425;
        }
        else {
            Launcher.lightColor = 0.7;
        }

        /* ===================
         *  CONTROL LAUNCHER
         ================== */

        if (gamepad2.right_trigger >= 0.2) {
            Launcher.isLaunching = true;
        }
        else if (gamepad2.left_trigger >= 0.2) {
            Launcher.isLaunching = true;
        }
        else {
            Launcher.isLaunching = false;
        }

        /* ===================
         *  CONTROL INTAKE
         ================== */

        if (gamepad2.left_bumper) {
            Launcher.isIntaking = true;
            Launcher.isIntakingBackwards = false;
        }
        else if (gamepad2.right_bumper) {
            Launcher.isIntakingBackwards = true;
            Launcher.isIntaking = false;
        }
        else {
            Launcher.isIntaking = false;
            Launcher.isIntakingBackwards = false;
        }

        /* ===================
         *  SETTINGS CODE
         ================== */

        if (gamepad2.backWasPressed() || gamepad1.backWasPressed()) { // Field Centric
            isFieldCentric = !isFieldCentric;
        }

        /* ======================
         *  MATCH LOADER CONTROL
         ===================== */

        if (gamepad2.aWasPressed() || gamepad1.aWasPressed()) {
            Launcher.isMatchLoaderActive = !Launcher.isMatchLoaderActive;
        }

        /* =============
         *  DRIVE CODE
         ============ */

        headingPower = gamepad1.right_stick_x;

         if (isFieldCentric) {
            powers = ManualDrive.fieldCentric(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    headingPower,
                    follower.pose().heading()
            );
        }
        else if (!isFieldCentric) {
            follower.manual(
                    -gamepad1.left_stick_y,
                    -gamepad1.left_stick_x,
                    -gamepad1.right_stick_x
            );
        }

        /* ====================
         *  TURRET CONTROLLER
         =================== */

        targetHeading = robotPoint.getY() >= 70 ?
                Math.toDegrees(Math.atan2(
                        RightHive.getY() - robotPoint.getY(),
                        RightHive.getX() - robotPoint.getX()))
                :
                Math.toDegrees(Math.atan2(
                        LeftHive.getY() - robotPoint.getY(),
                        LeftHive.getX() - robotPoint.getX()
        ));

        maxTurret.update(robotPoint, targetHeading); // YOU USED PURPLELIB!!!

        /* ==================
         *  TELEMETRY DATA
         ================= */
        telemetry.addData("X", stephenPose.x());
        telemetry.addData("Y", stephenPose.y());
        telemetry.addData("Field Centric", isFieldCentric);
        telemetry.addData("Heading", Math.toDegrees(stephenPose.heading()));
        telemetry.addData("Matchloader Active: ", Launcher.isMatchLoaderActive);
        telemetry.addData("distance", targetDistance);
        telemetry.addData("robot angle", robotPoint.getAngle());
        telemetry.addData("turret angle", maxTurret.currentTurretAngle);
        telemetry.addData("turret ticks", maxTurret.turretTicks);
        telemetry.addData("total turret angle: ", maxTurret.currentTotalAngle);
        telemetry.addData("turret Target", maxTurret.turretTarget);
        telemetry.addData("error ", maxTurret.error);
        telemetry.addLine();

        // UPDATE
        if (isFieldCentric) {
            ManualDrive.driveOrHold(follower, powers);
        }

        Launcher.update(targetDistance, stephenPose);
        telemetry.update();
    }
}
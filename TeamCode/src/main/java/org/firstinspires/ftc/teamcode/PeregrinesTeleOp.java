package org.firstinspires.ftc.teamcode;


import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;
import org.firstinspires.ftc.teamcode.systems.MaxTurret;
import org.firstinspires.ftc.teamcode.systems.PeregrineConfiguration;

import static com.pedropathing.api.Paths.curve;
import static com.pedropathing.api.Paths.line;
import static com.pedropathing.paths.interpolator.Interpolator.linear;

@TeleOp (name = "(!) Comp TeleOp")
public class PeregrinesTeleOp extends OpMode {
    Follower follower;
    Pose stephenPose;
    Point robotPoint, tar;
    double targetHeading, targetDistance, headingPower;
    boolean isBlue, isFieldCentric;
    public static final Point RightHive = new Point(56, 57);
    public static final Point LeftHive = new Point(56, 85);
    DrivePowers powers;

    MaxTurret turret = new MaxTurret();

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(PeregrineConfiguration.endPose);

        stephenPose = follower.pose();
        turret.init(hardwareMap);

        robotPoint = new Point(stephenPose.x(), stephenPose.y(), stephenPose.heading());

        isFieldCentric = false;

        isBlue = PeregrineConfiguration.isBlueTeam;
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
            PeregrineConfiguration.launcher.factor += 0.01;
            //PeregrineConfiguration.launcher.targetVelocity += 10;
        }
        if (gamepad2.dpadDownWasPressed()) {
            PeregrineConfiguration.launcher.factor -= 0.01;
            //PeregrineConfiguration.launcher.targetVelocity -= 10;
        }

        if (gamepad2.yWasPressed()) {
            PeregrineConfiguration.launcher.isMatchLoaderActive = !PeregrineConfiguration.launcher.isMatchLoaderActive;
        }

        /*
        if (robotPoint.getY() >= 75) {
            tar = RightHive;
        }
        else {
            tar = LeftHive;
        }
         */

        tar = new Point(56, 71);

        targetDistance = Math.hypot(tar.getX() - stephenPose.x(), tar.getY() - stephenPose.y());


        /* ===================
         *  LIGHT COLOR CODE
         ================== */

        if (follower.pose().x() >= 46 && follower.pose().x() <= 70) {
            PeregrineConfiguration.launcher.lightColor = 0.425;
        }
        else {
            PeregrineConfiguration.launcher.lightColor = 0.7;
        }

        /* ===================
         *  CONTROL LAUNCHER
         ================== */

        if (gamepad2.right_trigger >= 0.2) {
            PeregrineConfiguration.launcher.isLaunching = true;
            PeregrineConfiguration.launcher.reverse = false;
        }
        else if (gamepad2.left_trigger >= 0.2) {
            PeregrineConfiguration.launcher.reverse = true;
            PeregrineConfiguration.launcher.isLaunching = false;
        }
        else {
            PeregrineConfiguration.launcher.isLaunching = false;
            PeregrineConfiguration.launcher.reverse = false;
        }

        /* ===================
         *  CONTROL INTAKE
         ================== */


        if (gamepad2.left_bumper) {
            PeregrineConfiguration.launcher.isIntaking = false;
            PeregrineConfiguration.launcher.isIntakingBackwards = true;
        }
        else if (gamepad2.right_bumper || gamepad1.right_bumper) {
            PeregrineConfiguration.launcher.isIntaking = true;
            PeregrineConfiguration.launcher.isIntakingBackwards = false;
        }
        else if (!PeregrineConfiguration.launcher.isLaunching) {
            PeregrineConfiguration.launcher.isIntaking = false;
            PeregrineConfiguration.launcher.isIntakingBackwards = false;
        }

        /* ===================
         *  SETTINGS CODE
         ================== */

        if (gamepad2.backWasPressed() || gamepad1.backWasPressed()) { // Field Centric
            isFieldCentric = !isFieldCentric;
        }

        if (gamepad2.bWasPressed()) PeregrineConfiguration.launcher.AutoShoot = !PeregrineConfiguration.launcher.AutoShoot;

        /* ======================
         *  MATCH LOADER CONTROL
         ===================== */

        if (gamepad2.aWasPressed() || gamepad1.aWasPressed()) {
            PeregrineConfiguration.launcher.isMatchLoaderActive = !PeregrineConfiguration.launcher.isMatchLoaderActive;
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


        targetHeading = robotPoint.getY() <= 75 ?
                Math.toDegrees(Math.atan2(
                        RightHive.getY() - robotPoint.getY(),
                        RightHive.getX() - robotPoint.getX()))
                :
                Math.toDegrees(Math.atan2(
                        LeftHive.getY() - robotPoint.getY(),
                        LeftHive.getX() - robotPoint.getX()
        ));

        // TODO: TESTING CHANGING AIMING POINT TO CENTER OF HIVE
        targetHeading = Math.toDegrees(Math.atan2(71 - robotPoint.getY(), 52 - robotPoint.getX()));

        turret.update(robotPoint, targetHeading); // YOU USED PURPLELIB!!!

        /* ==================
         *  TELEMETRY DATA
         ================= */
        telemetry.addLine("Position | ")
                .addData("X", "%.2f", robotPoint.getX())
                .addData("Y", "%.2f", robotPoint.getY())
                .addData("H", "%.2f", Math.toDegrees(stephenPose.heading()));

        telemetry.addLine("Launcher | ")
        .addData("Cur: ", PeregrineConfiguration.launcher.flywheel.getVelocity())
        .addData("Tar: ", PeregrineConfiguration.launcher.targetVelocity)
        .addData("Distance: ", targetDistance)
        .addData("Factor", PeregrineConfiguration.launcher.factor);

        telemetry.addData("AutoShoot", PeregrineConfiguration.launcher.AutoShoot);

        telemetry.addLine("Turret Info:");
        telemetry.addData("| turret angle", turret.currentTurretAngle);
        telemetry.addData("| turret ticks", turret.turretTicks);
        telemetry.addData("| total turret angle: ", turret.currentTotalAngle);
        telemetry.addData("| turret Target", turret.turretTarget);
        telemetry.addData("| error ", turret.error);
        telemetry.addData("| target", targetHeading);
        telemetry.addLine();

        // UPDATE
        if (isFieldCentric) {
            ManualDrive.driveOrHold(follower, powers);
        }

        PeregrineConfiguration.launcher.update(targetDistance, stephenPose);
        telemetry.update();
    }
}
package org.firstinspires.ftc.teamcode;

import static org.firstinspires.ftc.robotcore.external.BlocksOpModeCompanion.telemetry;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.purple.Point;

public class PeregrineLauncher {
    public boolean isLaunching, isIntaking, isIntakingBackwards, isMatchLoaderActive, isGateOpen, isBusy;
    public double lightColor = 0.7;
    public static double servoOpenPositionCauseISaidSo = 0.7;
    Pose target;
    public double yIntercept = 1069.38963;
    boolean launching = false;
    HardwareMap hwMap;
    Servo gate, matchLoader, light;
    public DcMotorEx flywheel, intake;
    public double targetVelocity;
    public static double launcher_p = 200, launcher_f = 15.587;

    public PeregrineLauncher() {
        isBusy = false;
    }

    public void init(HardwareMap hwMap) {
        this.hwMap = hwMap;

        //turret = new PeregrineTurret(hwMap, robot);
        //turret.init();
        flywheel = (DcMotorEx) this.hwMap.dcMotor.get("shooter");
        flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));

        intake = (DcMotorEx) this.hwMap.dcMotor.get("intake");
        intake.setDirection(DcMotorSimple.Direction.REVERSE);
        intake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        matchLoader = (Servo) this.hwMap.servo.get("mll");

        light = (Servo) this.hwMap.servo.get("light");
        gate = (Servo) this.hwMap.servo.get("gate");

        isMatchLoaderActive = false;
        isGateOpen = false;
    }

    public void update(double distance, Pose robot) {
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));
        //turret.loop(200, new Point(robot.x(), robot.y(), robot.heading()));
        if (robot.y() >= 70) {
            target = new Pose(57, 84);
        }
        else {
            target = new Pose(57, 57);
        }

        if (isLaunching) {
            targetVelocity = (0.0781046 * distance) + 1069.38963;
            flywheel.setVelocity(1.035*targetVelocity);
            isBusy = true;
            launching = (flywheel.getVelocity() > targetVelocity - 15 && !launching);
            if (launching && !MaxTurret.isMoving) {
                isIntaking = true;
            }
            else {
                isIntaking = false;
            }
        }
        else {
            flywheel.setVelocity(0);
            isGateOpen = false;
            isBusy = false;
            launching = false;
        }

        if (isIntaking) {
            intake.setPower(-1);
        }
        else if (isIntakingBackwards) {
            intake.setPower(1);
        }
        else {
            intake.setPower(0);
        }

        if (isMatchLoaderActive) {
            matchLoader.setPosition(0.45);
        }
        else {
            matchLoader.setPosition(0.0);
        }

        if (isGateOpen) {
            gate.setPosition(servoOpenPositionCauseISaidSo);
        }
        else {
            gate.setPosition(1.0);
        }

        light.setPosition(lightColor);

    }

    public static double determineRotationDirection(double current, double target) {
        double clockwiseDegrees;
        double counterclockwiseDegrees;

        // Determine the larger of the two headings
        if (target > current) {
            counterclockwiseDegrees = target - current;
            clockwiseDegrees = 360 - counterclockwiseDegrees;
        }
        else {
            clockwiseDegrees = current - target;
            counterclockwiseDegrees = 360 - clockwiseDegrees;
        }

        if (clockwiseDegrees < counterclockwiseDegrees) {
            return -clockwiseDegrees;
        }
        else {
            return counterclockwiseDegrees;
        }
    }
}

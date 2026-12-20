package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.VoltageSensor;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.systems.MaxTurret;

public class PeregrineLauncher {
    public boolean isLaunching, isIntaking, isIntakingBackwards, isMatchLoaderActive, isGateOpen, isBusy;

    public VoltageSensor voltageSensor;

    public boolean AutoShoot = true;

    public boolean reverse;

    public enum STATES {
        IDLE, SPINUP, LAUNCHING, RESET
    }

    public double targetVelocity = 0.0;
    public double voltageTuner;
    public double factor = 1.04;

    ElapsedTime timer;
    ElapsedTime timer2;

    public STATES state = STATES.IDLE;
    double CycleTime = 3.5;
    public double lightColor = 0.7;
    public static double servoOpenPositionCauseISaidSo = 0.7;
    Pose target;
    HardwareMap hwMap;
    Servo gate, matchLoader, light;
    DcMotorEx flywheel, intake;
    public static double launcher_p = 290, launcher_f = 15.69; // - Tuned at 12.7 volts
    //public static double launcher_p = 18.2, launcher_f = 14.794; // Tuned at 13.5 volts

    public PeregrineLauncher() {
        isBusy = false;
    }

    public void init(HardwareMap hwMap) {
        this.hwMap = hwMap;
        voltageSensor = hwMap.get(VoltageSensor.class, "Control Hub");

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

        timer = new ElapsedTime();
        timer2 = new ElapsedTime();

        voltageTuner = (double) 0.967*(12.7 / voltageSensor.getVoltage());

        matchLoader.setPosition(0.0);
    }

    public void update(double distance, Pose robot) {
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));

        //factor = (voltageSensor.getVoltage() >= 13.0) ? 0.9 : 1.0;
        targetVelocity = (double) factor*(voltageTuner*((1.77949*distance) + 1063.44562));

        //turret.loop(200, new Point(robot.x(), robot.y(), robot.heading()));
        if (robot.y() >= 70) {
            target = new Pose(57, 84);
        }
        else {
            target = new Pose(57, 57);
        }


        if (AutoShoot) {
            if (isLaunching) {
                flywheel.setVelocity(targetVelocity);
                isBusy = true;
                if (flywheel.getVelocity() > targetVelocity - 10 && !MaxTurret.isMoving) {
                    isIntaking = true;
                    timer2.reset();
                } else {
                    isIntaking = false;
                }
            } else {
                if (flywheel.getVelocity() >= 10) flywheel.setPower(-0.5);
                else flywheel.setVelocity(0.0);
                isGateOpen = false;
                isBusy = false;
            }
        }

        if (reverse) flywheel.setPower(-0.5);
        else if (!AutoShoot) launcherUpdate();



        if (isIntaking) intake.setPower(-0.85);
        else if (isIntakingBackwards) intake.setPower(1);
        else intake.setPower(0);

        if (isMatchLoaderActive) matchLoader.setPosition(0.42);
        else matchLoader.setPosition(0.0);

        if (isGateOpen) gate.setPosition(servoOpenPositionCauseISaidSo);
        else gate.setPosition(1.0);


        light.setPosition(lightColor);

    }

    public void launcherUpdate() {
        switch (state) {
            case IDLE:
                flywheel.setVelocity(0.0);
                if (isLaunching) {
                    state = STATES.SPINUP;
                    isBusy = true;
                }
                break;
            case SPINUP:
                isBusy = true;
                flywheel.setVelocity(targetVelocity);
                if (!isLaunching) state = STATES.RESET;
                else if (flywheel.getVelocity() >= targetVelocity - 10) {
                    state = STATES.LAUNCHING;
                    timer.reset();
                }
                break;
            case LAUNCHING:
                flywheel.setVelocity(targetVelocity);
                isIntaking = !MaxTurret.isMoving;
                if (!isLaunching) state = STATES.RESET;
                else if (timer.seconds() >= CycleTime) {
                    timer.reset();
                    state = STATES.RESET;
                }
                break;
            case RESET:
                isLaunching = false;
                isBusy = false;
                isIntaking = false;
                state = STATES.IDLE;
                break;
        }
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

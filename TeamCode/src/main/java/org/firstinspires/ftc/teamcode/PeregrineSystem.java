package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

public class PeregrineSystem {
    public DcMotorEx motorLaunch, intake;
    public Servo matchLoaderLeft, matchLoaderRight, color;
    public static double launcher_p = 0.0007, launcher_f = 0.0002; // TODO toon ts
    private boolean isLaunching = false;
    private double intakePower = 0;
    private double launchPower = 0;
    private boolean isIntaking = false;

    private boolean isRight = true;

    private double currentHeading;
    public static double currentVelocity;
    public static double targetVelocity = -211.67922;

    public static double lightColor = 0.7;
    public boolean autoAlign = false;

    private boolean isBusy = false;

    public boolean isMatchLoaderActive = false;


    public void init(HardwareMap hwMap) {
        motorLaunch = (DcMotorEx) hwMap.dcMotor.get("shooter");
        motorLaunch.setDirection(DcMotorSimple.Direction.REVERSE);
        motorLaunch.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        motorLaunch.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorLaunch.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        /*motorLaunch.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));*/

        intake = (DcMotorEx) hwMap.dcMotor.get("intake");
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        matchLoaderLeft = (Servo) hwMap.servo.get("mll");
        matchLoaderRight = (Servo) hwMap.servo.get("mlr");

        color = (Servo) hwMap.servo.get("light");

    }

    public double move(double roboX, double roboY, double heading) {
        double targetX = 0.0;
        double targetY = 0.0;
        double turn = 0.0;

        if (roboX > 71) {
            targetX = 57;
            targetY = 57;
        }
        if (roboX < 71) {
            targetX = 57;
            targetY = 86;
        }

        double a = targetX - roboX;
        double b = targetY - roboY;
        double angle = Math.toDegrees(Math.atan2(b, a));

        if (a > 0) {
            turn = heading + angle;
        }
        if (a <= 0) {
            turn = -(heading + angle);
        }

        return angle;
    }

    public void update(double distance) {
        //motorLaunch.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
        //        new PIDFCoefficients(launcher_p, 0, 0, launcher_f));

        double thing = 17.51116*distance+targetVelocity;

        currentVelocity = motorLaunch.getVelocity();

        if (launchPower >= 0.5) {
            motorLaunch.setVelocity(1000);
            isBusy = true;
        }
        else {
            isBusy = false;
            motorLaunch.setVelocity(0);
        }

        intake.setPower(intakePower);

        if (isMatchLoaderActive) {
            matchLoaderRight.setPosition(1.0);
            matchLoaderLeft.setPosition(0.0);
        }
        else {
            matchLoaderLeft.setPosition(0.5);
            matchLoaderRight.setPosition(0.25);
        }

        color.setPosition(lightColor);
    }

    public boolean isBusy() {
        return isBusy;
    }

    public void setIntake(double power) {
        intakePower = power;
    }
    public void setLauncher(double power) {
        launchPower = power;
    }

    public static double calculateDistance(double x1, double y1, double x2, double y2) {
        return Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
    }
    public static double normalizeAngle(double angle) {
        return ((angle % 360) + 360) % 360;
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
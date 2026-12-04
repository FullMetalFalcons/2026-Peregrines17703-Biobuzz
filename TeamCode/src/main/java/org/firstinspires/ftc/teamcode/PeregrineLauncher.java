package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.purple.Point;

public class PeregrineLauncher {
    public boolean isLaunching;
    public boolean isIntaking;
    public double lightColor = 0.7;
    public boolean isMatchLoaderActive;
    public boolean isIntakingBackwards;
    Pose target;

    private double wantedVelocity;
    private double currentVelocity;

    public boolean isGateOpen;
    public PeregrineTurret turret;

    private boolean isBusy;

    HardwareMap hwMap;

    Servo gate, matchLoaderLeft, matchLoaderRight, light;
    DcMotorEx flywheel, intake;
    public static double launcher_p = 0.0007, launcher_f = 0.0002; // TODO toon ts

    public PeregrineLauncher() {
        //turret = new PeregrineTurret(hwMap, robot);
        isBusy = false;
    }

    public void init(HardwareMap hwMap, Point robot) {
        this.hwMap = hwMap;

        turret = new PeregrineTurret(hwMap, robot);
        turret.init();
        flywheel = (DcMotorEx) this.hwMap.dcMotor.get("shooter");
        flywheel.setDirection(DcMotorSimple.Direction.REVERSE);
        flywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        /*motorLaunch.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));*/

        intake = (DcMotorEx) this.hwMap.dcMotor.get("intake");
        intake.setDirection(DcMotorSimple.Direction.FORWARD);
        intake.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        intake.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        intake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        matchLoaderLeft = (Servo) this.hwMap.servo.get("mll");
        //matchLoaderRight = (Servo) this.hwMap.servo.get("mlr");

        light = (Servo) this.hwMap.servo.get("light");
        //gate = (Servo) this.hwMap.servo.get("mll");

        isMatchLoaderActive = false;
        isGateOpen = false;

        //gate.setPosition(0);
        matchLoaderLeft.setPosition(0.5);
        //matchLoaderRight.setPosition(0.25);
    }

    public void update(double distance, Pose robot) {
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));
        turret.loop(200, new Point(robot.x(), robot.y(), robot.heading()));
        if (robot.y() >= 70) {
            target = new Pose(57, 84);
        }
        else {
            target = new Pose(57, 57);
        }

        if (isLaunching) {
            double targetVelocity = distance;
            flywheel.setVelocity(targetVelocity);
            isBusy = true;
            if (flywheel.getVelocity() > targetVelocity - 100) {
                isGateOpen = true;
                isIntaking = true;
            }
            else {
                isGateOpen = false;
            }
        }
        else {
            flywheel.setVelocity(0);
            isGateOpen = false;
            isBusy = false;
        }

        if (isIntaking) {
            intake.setPower(1);
        }
        else if (isIntakingBackwards) {
            intake.setPower(-1);
        }
        else {
            intake.setPower(0);
        }

        if (isMatchLoaderActive) {
            //matchLoaderRight.setPosition(1.0);
            matchLoaderLeft.setPosition(0.5);
        }
        else {
            matchLoaderLeft.setPosition(0.0);
            //matchLoaderRight.setPosition(0.5);
        }

        /*if (isGateOpen) {
            gate.setPosition(0.5);
        }
        else {
            gate.setPosition(0.0);
        }*/

        light.setPosition(lightColor);

    }

    public void launchBalls() {
        int curState = 1;
        switch (curState) {
            case 1:
                if (!isBusy) {
                    isLaunching = true;
                    if (currentVelocity >= wantedVelocity) {
                        curState = 2;
                    }
                }
                break;
            case 2:
                if (!isBusy) {

                }
        }
    }
}

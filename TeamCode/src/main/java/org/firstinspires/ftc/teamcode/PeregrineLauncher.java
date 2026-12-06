package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.ElapsedTime;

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
    public double yIntercept = 1069.38963;

    public boolean isGateOpen;
    public PeregrineTurret turret;

    private boolean isBusy;

    HardwareMap hwMap;

    Servo gate, matchLoader, light;
    DcMotorEx flywheel, intake;
    public static double launcher_p = 51.12, launcher_f = 14.587;

    public PeregrineLauncher() {
        //turret = new PeregrineTurret(hwMap, robot);
        isBusy = false;
    }

    public void init(HardwareMap hwMap, Point robot) {
        this.hwMap = hwMap;

        //turret = new PeregrineTurret(hwMap, robot);
        //turret.init();
        flywheel = (DcMotorEx) this.hwMap.dcMotor.get("shooter");
        flywheel.setDirection(DcMotorSimple.Direction.FORWARD);
        flywheel.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        flywheel.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        /*motorLaunch.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(launcher_p, 0, 0, launcher_f));*/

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

        gate.setPosition(1.0);
        matchLoader.setPosition(0.5);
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
            double targetVelocity = (0.0781046 * distance) + 1069.38963;
            flywheel.setVelocity(targetVelocity);
            isBusy = true;
            if (flywheel.getVelocity() > targetVelocity - 50) {
                isGateOpen = true;
                isIntaking = true;
            }
            else {
                isGateOpen = false;
                isIntaking = false;
            }
        }
        else {
            flywheel.setVelocity(0);
            isGateOpen = false;
            isIntaking = false;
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
            matchLoader.setPosition(0.5);
        }
        else {
            matchLoader.setPosition(0.0);
        }

        if (isGateOpen) {
            gate.setPosition(0.7);
        }
        else {
            gate.setPosition(1.0);
        }

        light.setPosition(lightColor);

    }
}

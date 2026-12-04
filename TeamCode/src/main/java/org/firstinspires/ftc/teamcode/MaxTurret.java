package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.teamcode.purple.Point;

public class MaxTurret {

    public DcMotorEx turret;

    public double currentTurretAngle, currentTotalAngle, targetAngle;

    /* how the angles work on ts thing
            0
            |
     90 ------- 270
            |
           180
     */
    public double turretP, turretI, turretD, turretF;
    public double gearRatio = (double) 74 /24;
    public double ticksPerRev = 384.5;
    public double ticksPerDegree = (gearRatio * ticksPerRev) / 360;
    public double turretTicks;
    public double tolerance = 0.1;
    public double turretTarget;

    public void init(HardwareMap hwMap)
    {
        turret = (DcMotorEx) hwMap.dcMotor.get("turret");
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void update(Point robot, double targetAngle)
    {
        this.targetAngle = targetAngle;
        turretTicks = turret.getCurrentPosition();
        currentTurretAngle = (turretTicks / ticksPerDegree);
        currentTotalAngle = robot.getAngle() + currentTurretAngle;
        keepAxis();

        getTurretAngle(robot, targetAngle);
    }

    void keepAxis() //puts the turrets angles on the same angle axis as the pinpoint for easier adding
    {
        if (currentTurretAngle >= 360)
        {
            currentTurretAngle -= 360;
            turretTicks -= (ticksPerDegree * 360);
            currentTotalAngle -= 360;
        }
        else if (currentTurretAngle < 0)
        {
            currentTurretAngle += 360;
        }
    }

    void getTurretAngle(Point robot, double targetAngle)
    {
        if (robot.getAngle() < targetAngle)
        {
            turretTarget = Math.abs(robot.getAngle() - targetAngle);
        }
        else
        {
            turretTarget = targetAngle - robot.getAngle() + 360;
        }
    }
}
//get target angle and get robot angle. subtract the larger one and thats our value
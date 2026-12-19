package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.purple.Point;
import org.firstinspires.ftc.teamcode.pedro.HeadingPIDF;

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
    public double turretP = 0.05, turretI = 0, turretD = 0.0004, turretF = 0.0005;
    public double gearRatio = (double) 74 /24;
    public double ticksPerRev = 384.5;
    public double ticksPerDegree = (gearRatio * ticksPerRev) / 360;
    public double turretTicks;
    public double tolerance = 1;
    public double turretTarget;
    public double error;
    HeadingPIDF headingPIDF;

    public static boolean isMoving = false;

    public void init(HardwareMap hwMap)
    {
        turret = (DcMotorEx) hwMap.dcMotor.get("turret");
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        /*turret.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(7, 0, -4, 0.8));*/
        headingPIDF = new HeadingPIDF(turretP,turretI,turretD,turretF);
    }

    public void update(Point robot, double targetAngle)
    {
        headingPIDF.setCoefficients(turretP, turretI, turretD, turretF);
        this.targetAngle = targetAngle;
        turretTicks = turret.getCurrentPosition() + PeregrineConfiguration.turretTransferError;
        currentTurretAngle = (turretTicks / ticksPerDegree);
        currentTotalAngle = robot.getAngle() + currentTurretAngle;


        getTurretAngle(robot, targetAngle);

        if (turretTarget > 90)
        {
            turretTarget -= 360;
        }
        else if (turretTarget < -270)
        {
            turretTarget += 360;
        }

        error = turretTarget - currentTurretAngle;

//        if (Math.abs(currentTurretAngle - turretTarget) >= tolerance) //if the error isnt within the tolerance
//        {
//            turret.setPower(getDirection() * 0.5); //ts doesnt account for reset angle btw. so dont wire manage if this is still the code
//        }
//        else
//        {
//            turret.setPower(0);
//        }

        if (error >= tolerance) {
            isMoving = true;
        }
        else {
            isMoving = false;
        }

        turret.setPower(headingPIDF.calculate(error));
    }

//    void keepAxis() //puts the turrets angles on the same angle axis as the pinpoint for easier adding
//    {
//        if (currentTurretAngle >= 360)
//        {
//            currentTurretAngle -= 360;
//            turretTicks -= (ticksPerDegree * 360); //no idea if this does anything but im keeping it
//            currentTotalAngle -= 360;
//        }
//        else if (currentTurretAngle < 0)
//        {
//            currentTurretAngle += 360;
//        }
//
//        if (currentTotalAngle >= 360)
//        {
//            currentTotalAngle -= 360;
//        }
//        else if (currentTotalAngle < 0)
//        {
//            currentTotalAngle += 360;
//        }
//    }

    public static double normalizeAngle(double angle) {
        if (angle > 360) {
            return angle - 360;
        } else if (angle < 0) {
            return angle + 360;
        } else {
            return angle;
        }
    }

    public static double normalizeError(double angle)
    {
        return ((angle + 180) % 360 + 360) % 360 - 180;
    }

    void getTurretAngle(Point robot, double targetAngle) //gets where the turret should be relative to the robot (i.e. if the robot is facing 90, the angle to target is 120, this sets the turret target at 30)
    {
        turretTarget = normalizeAngle(targetAngle - Math.toDegrees(robot.getAngle()));
    }
    //get target angle and get robot angle. subtract the larger one and thats our value

//    double getDirection()
//    {
//        //TODO: Make it account for the reset angle
//        //possible idea for making it account for reset angle: depending on if its right or left then it sees if the travel distance is greater than the distance to the reset angle in that direction.
//        // if its true then it flips the direction
//
//
//        //motor power 1 is clockwise, that means turret spins counterclockwise so invert el direction
//        //https://math.stackexchange.com/questions/1366869/calculating-rotation-direction-between-two-angles
//        //source for this logic
//        if (error < 0)
//            error += 360;
//
//        if (error >= 180)
//        {
//            return -1;
//        }
//        else
//            return 1;
//    }
}
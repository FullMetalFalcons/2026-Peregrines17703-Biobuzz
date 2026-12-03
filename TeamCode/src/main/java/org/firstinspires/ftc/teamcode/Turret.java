package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.util.ElapsedTime;

import java.lang.Math;

import org.firstinspires.ftc.teamcode.purple.Point;

public class Turret {
    public DcMotorEx turret;

    public Point location;
    public Point target;
    public double turretFieldAngle; // Track turret angle separately from robot

    public ElapsedTime time_passed;

    // Proportional gain for turret positioning (tune this on your robot)
    public static double turret_p = 0.05;

    public Point RightHive = new Point(58, 58);
    public Point LeftHive = new Point(58, 84);

    // Conversion factor: ticks per degree
    private final double ticksPerDegree = ((74.0 / 24.0) * 384.5) / 360;
    //multiplied by 384.5 because thats what gobilda says the ticks per rev are for a 435 rpm motor. 74/24 is the gear ratio meaning that it takes 74/24 * 384.5 ticks per rev
    //divide it by 360 to get the ticks per degree

    public void init(HardwareMap hwMap, Point robot) {
        turret = (DcMotorEx) hwMap.dcMotor.get("turret");
        turret.setDirection(DcMotorSimple.Direction.REVERSE);
        turret.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        // Use RUN_WITHOUT_ENCODER when handling custom proportional math in software
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        location = new Point(robot.getX(), robot.getY(), robot.getAngle());
        turretFieldAngle = robot.getAngle();
        target = RightHive;
    }

    public double getDistance(Point robot) {
        Point tar = (robot.getY() >= 75) ? RightHive : LeftHive;
        if (robot.getY() >= 75) {
            tar = RightHive;
        }
        if (robot.getY() < 75) {
            tar = LeftHive;
        }
        else { tar = RightHive; }

        return Math.abs(Math.sqrt(
                (Math.pow(tar.getX()-robot.getX(), 2)) +
                        (Math.pow(tar.getY()-robot.getY(), 2))
        ));
    }

    public static double errorDeg;
    public void loop(Point robot) {
        target = (robot.getY() >= 75) ? RightHive : LeftHive;

        double fieldAngleToTarget = Math.toDegrees(
                Math.atan2(target.getY() - robot.getY(), target.getX() - robot.getX()));

        double desired = fieldAngleToTarget - robot.getAngle() - 80; // degrees, turret-relative
        if (desired > 270) desired -= 360;   // same window as Kestrel
        if (desired < -40) desired += 360;

        double turretAngle = turret.getCurrentPosition() / ticksPerDegree;
        errorDeg = desired - turretAngle;            // <-- the missing piece

        double power = errorDeg * turret_p;
        power = Math.max(-0.4, Math.min(0.4, power));
        turret.setPower(Math.abs(errorDeg) > 1.0 ? power : 0);

        turretFieldAngle = robot.getAngle() + turretAngle;
    }
    public double calculateOffset(Point target, Point robot) {
        double offset = 0.0;

        double angle_of_breaking = robot.getAngle() + 270;

        // Calculate angle to target relative to field grid
        double wantedAngle = Math.toDegrees(Math.atan2(target.getY() - location.getY(), target.getX() - location.getX()));
        double currentHeading = robot.getAngle();

        double diff = wantedAngle - currentHeading;

        // Normalize angle difference to [-180, 180] for smooth shortest-path rotation
        if (diff >= angle_of_breaking) diff -= 360;

        return diff;
    }
}
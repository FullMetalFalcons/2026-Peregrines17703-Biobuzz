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
import org.firstinspires.ftc.teamcode.purple.TurretDirection;

public class PeregrineTurret {
    public DcMotorEx turret;
    double currentAngle, tolerance, lastMotorPosition;
    TurretDirection left, right;
    double turret_p, turret_f;
    public double distance;

    HardwareMap hwMap;
    public PeregrineTurret(HardwareMap hwMap, Point robot) {
        this.hwMap = hwMap;
        currentAngle = robot.getAngle();
    }

    public void init() {
        turret = (DcMotorEx) hwMap.dcMotor.get("turret");
        left = new TurretDirection(true);
        right = new TurretDirection(false);
        lastMotorPosition = turret.getCurrentPosition();
        turret.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(turret_p, 0, 0, turret_f));
        turret.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }

    public void loop(double targetAngle, Point robot) {
        left.update(currentAngle, targetAngle, robot.getAngle());
        right.update(currentAngle, targetAngle, robot.getAngle());
        double move;

        if (left.isDead()) {
            move = -right.getDistance();
        }
        else if (right.isDead()) {
            move = left.getDistance();
        }
        else if (left.getDistance() <= right.getDistance()) {
            move = left.getDistance();
        }
        else {
            move = -right.getDistance();
        }

        if (Math.abs(move) >= tolerance) {
            goTo(move);
        }
        else {
            turret.setVelocity(0);
        }
    }

    private void goTo(double distance) {
        double ticksPerRevolution = (74/24) * 384.5; // allegedly 384.5 is the ticks per rev on a 435 (according to gobilda) and 74/24 is gear ratio
        double factor = ticksPerRevolution / 360;

        distance = this.distance;

        if (distance * factor > turret.getCurrentPosition()) {
            if (distance >= 0) {
                //turret.setVelocity(100);
                turret.setPower(0.5*distance/360);
            } else if (distance < 0) {
                turret.setPower(-0.5*distance/360);
            }
        }

    }
}

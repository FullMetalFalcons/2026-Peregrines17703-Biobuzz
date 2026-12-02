package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.purple.TurretDirection;

public class PeregrineTurret {
    DcMotorEx turret;
    double currentAngle, tolerance, lastMotorPosition;
    TurretDirection left, right;
    double turret_p, turret_f;

    HardwareMap hwMap;
    public PeregrineTurret(HardwareMap hwMap, Pose robot) {
        this.hwMap = hwMap;
        currentAngle = robot.heading();
    }

    public void init() {
        turret = (DcMotorEx) hwMap.dcMotor.get("turret");
        left = new TurretDirection(true);
        right = new TurretDirection(false);
        lastMotorPosition = turret.getCurrentPosition();
        turret.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(turret_p, 0, 0, turret_f));
    }

    public void loop(double targetAngle, Pose robot) {
        left.update(currentAngle, targetAngle, robot.heading());
        right.update(currentAngle, targetAngle, robot.heading());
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
        double ticksPerRevolution = 1400; // TODO: Toon ts
        double factor = ticksPerRevolution / 360;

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

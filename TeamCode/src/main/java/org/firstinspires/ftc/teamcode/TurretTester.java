package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@TeleOp(name="MOM GET OUT")
public class TurretTester extends OpMode {
    DcMotorEx turret;

    @Override
    public void init() {
        turret = (DcMotorEx) hardwareMap.dcMotor.get("turret");
        turret.setDirection(DcMotorSimple.Direction.FORWARD);
        turret.setZeroPowerBehavior(DcMotorEx.ZeroPowerBehavior.BRAKE);
        turret.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        turret.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
    }

    @Override
    public void loop() {
        if (gamepad1.dpadLeftWasPressed()) {
            turret.setPower(0.5);
        }
        else if (gamepad1.dpadRightWasPressed()) {
            turret.setPower(-0.5);
        }
        else {
            turret.setPower(0);
        }

        telemetry.addData("ticks", turret.getCurrentPosition());
        telemetry.update();

    }
}

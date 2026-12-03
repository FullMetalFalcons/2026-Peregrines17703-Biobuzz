package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;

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

        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());
    }

    @Override
    public void init_loop()
    {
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

        if (turret.getCurrentPosition() < 400)
        {
            turret.setPower(1);
        }
        else
        {
            turret.setPower(0);
        }

        telemetry.addData("ticks", turret.getCurrentPosition());
        telemetry.update();

    }
}

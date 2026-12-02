package org.firstinspires.ftc.teamcode.Examples;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name="Autonomous")
public class blank extends OpMode {
    Follower follower;

    ElapsedTime timer;

    Pose startPose = new Pose(20, 50, Math.toRadians(90));
    Pose shootPose = new Pose(50, 60, Math.toRadians(80));
    Pose endPose = new Pose(90, 40, Math.toRadians(0));
    Path startToShoot;
    @Override
    public void init() {
        DcMotor hi = (DcMotor) hardwareMap.dcMotor.get("FlyWheel");
        follower.setPose(startPose);
        startToShoot = line(startPose, shootPose).linear(startPose, shootPose);
    }

    @Override
    public void loop() {
        follower.update();
    }
}
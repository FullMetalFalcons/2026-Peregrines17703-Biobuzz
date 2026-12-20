package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.systems.MaxTurret;
import org.firstinspires.ftc.teamcode.systems.PeregrineConfiguration;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;
import org.firstinspires.ftc.teamcode.purple.Route;

@Autonomous(name="[*] Dual Tip")
public class DualTip extends OpMode {
    Follower follower;
    public static final PoseFactory p = PoseFactory.degrees();

    public static final Pose startPose = p.of(30.5, 133.5, 270);
    public static final Pose shootPose = p.of(57, 120, 300);
    public static final Pose adjustPose = p.of(60, 100, 40);
    public static final Pose flowerPose = p.of(45, 96, 90);
    public static final Pose flower_CP = p.of(45, 96, 0);
    public static final Pose leftPark = p.of(10, 120, 0);
    public static final Pose rightPark = p.of(10, 90, 0);
    public static final Pose park_CP = p.of(61, 110, 0);

    public Pose park = leftPark;

    ElapsedTime timer;
    Point tar, bot;
    MaxTurret turret;

    int pathState;

    public static Route startToShoot, shootToAdjust, adjustToFlower, toPark;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        follower = Constants.create(hardwareMap);
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;
        follower.setPose(startPose);
        timer = new ElapsedTime();

        tar = new Point(56, 71);
        bot = new Point(follower.pose().x(), follower.pose().y(), follower.pose().heading());

        turret.init(hardwareMap);
    }

    @Override
    public void init_loop() {
        if (gamepad1.dpadLeftWasPressed() || gamepad2.dpadLeftWasPressed()) {
            park = leftPark;
        }
        if (gamepad1.dpadRightWasPressed() || gamepad2.dpadRightWasPressed()) {
            park = rightPark;
        }
        telemetry.addData("Park side",
                park.equals(leftPark) ? "Left" : "Right"
        );
        telemetry.update();

        PeregrineConfiguration.launcher.init(hardwareMap);
    }

    @Override
    public void start() {
        timer.reset();
        startToShoot = new Route(startPose, shootPose);
        shootToAdjust = new Route(shootPose, adjustPose);
        adjustToFlower = new Route(adjustPose, flower_CP, flowerPose);
        toPark = new Route(shootPose, park_CP, park);
        pathState = 1;
    }

    @Override
    public void loop() {
        bot.update(follower.pose().x(), follower.pose().y(), follower.pose().heading());
        PeregrineConfiguration.launcher.update(
                Math.hypot(tar.getY() - bot.getY(), tar.getX() - bot.getX()), bot.convertToPose()
        );
        turret.update(bot, Math.toDegrees(Math.atan2(tar.getY() - bot.getY(), tar.getX() - bot.getX())));

        PeregrineConfiguration.endPose = follower.pose();

        /*
        switch (pathState) {
            case 1:
                if (!follower.isBusy()) {
                    follower.follow(startToShoot.getPath());
                    pathState = 2;
                }
                break;
            case 2:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.launchBalls();
                    if (!PeregrineConfiguration.launcher.isBusy) {
                        pathState = 3;
                    }
                }
                break;
            case 3:
                if (!PeregrineConfiguration.launcher.isBusy) {
                    follower.follow(shootToAdjust.getPath());
                    pathState = 4;
                }
                break;
            case 4:
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isMatchLoaderActive = true;
                    follower.follow(adjustToFlower.getPath());
                    pathState = 5;
                }
                break;
            case 5:
                if (!follower.isBusy()) {



        }
        */
    }


    @Override
    public void stop() {
        PeregrineConfiguration.endPose = follower.pose();
        follower.stop();
        PeregrineConfiguration.launcher.isLaunching = false;
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;
    }
}

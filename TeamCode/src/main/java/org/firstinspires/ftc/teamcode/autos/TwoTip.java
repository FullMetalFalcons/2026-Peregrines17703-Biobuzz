package org.firstinspires.ftc.teamcode.autos;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.systems.MaxTurret;
import org.firstinspires.ftc.teamcode.systems.PeregrineConfiguration;
import org.firstinspires.ftc.teamcode.PeregrinesTeleOp;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.*;

@Autonomous(name="(!) Two Tip")
public class TwoTip extends OpMode {
    public static final PoseFactory p = PoseFactory.degrees();
    public static final Pose startPose = p.of(30, 7, 90);
    public static final Pose rightShoot = p.of(53.868, 12.57, 90);
    public static final Pose gardenIntake = p.of(9.05, 5.75, 180);
    public static final Pose CP_GardenIntake = p.of(78, 4.63, 0);
    public static final Pose WestFlowerShoot = p.of(44.2051, 127.239, 90);
    public static final Pose CP_ShootGarden = p.of(27, 116, 0);
    public static final Pose shootGarden = p.of(57.6688, 124.9546, 0);
    public static final Pose el_parko = p.of(8, 120, 0);
    public static final Pose CP_el_beep_boop_park = p.of(34, 116, 0);

    private final double cycleTime = 1.2;
    private double targetHeading;

    MaxTurret turret;

    private int pathState = 1;
    Follower follower;
    Point robot;
    ElapsedTime timer;

    public static Route startToShoot;
    public static Route shootToGarden;
    public static Route gardenToShoot;
    public static Route shootToWestFlower;
    public static Route parko;
    @Override
    public void init() {
        PeregrineConfiguration.launcher.isLaunching = false;
        PeregrineConfiguration.launcher.isIntaking = false;
        PeregrineConfiguration.launcher.isIntakingBackwards = false;
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        PeregrineConfiguration.launcher.isGateOpen = false;


        PeregrineConfiguration.endPose = startPose;
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        turret = new MaxTurret();
        turret.init(hardwareMap);
        timer = new ElapsedTime();
        robot = new Point(startPose.x(), startPose.y(), startPose.heading());
    }

    @Override
    public void start() {
        startToShoot = new Route(startPose, rightShoot);
        shootToGarden = new Route(rightShoot, CP_GardenIntake, gardenIntake);
        gardenToShoot = new Route(gardenIntake, CP_ShootGarden, shootGarden);
        shootToWestFlower = new Route(shootGarden, WestFlowerShoot);
        parko = new Route(WestFlowerShoot, CP_el_beep_boop_park, el_parko);
    }

    @Override
    public void loop() {
        follower.update();
        robot.update(follower.pose().x(), follower.pose().y(), follower.pose().heading());
        targetHeading = robot.getY() >= 70 ?
                Math.toDegrees(Math.atan2(
                        PeregrinesTeleOp.RightHive.getY() - robot.getY(),
                        PeregrinesTeleOp.RightHive.getX() - robot.getX()))
                :
                Math.toDegrees(Math.atan2(
                        PeregrinesTeleOp.LeftHive.getY() - robot.getY(),
                        PeregrinesTeleOp.LeftHive.getX() - robot.getX()
                ));

        turret.update(robot, targetHeading);


        switch (pathState) {
            case 1: // GO TO SHOOT
                if (!follower.isBusy()) {
                    follower.follow(startToShoot.getPath());
                    pathState = 2;
                }
                break;
            case 2:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 3;
                }
                break;
            case 3: // SHOOT
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        timer.reset();
                        pathState = 4;
                    }
                }
                break;
            case 4:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 5;
                }
                break;
            case 5:
                if (!follower.isBusy()) {
                    pathState = 6;
                }
                break;
            case 6:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 7;
                }
                break;
            case 7: // INTAKE FROM GARDEN
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isIntaking = true;
                    follower.follow(shootToGarden.getPath());
                    pathState = 8;
                }
                break;
            case 8:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 9;
                }
                break;
            case 9: // Wait for intake to finish
                if (!follower.isBusy()) {
                    if (timer.milliseconds() >= 250) {
                        pathState = 10;
                    }
                }
                break;
            case 10:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 11;
                }
                break;
            case 11: // Shoot garden intake
                if (!follower.isBusy()) {
                    follower.follow(gardenToShoot.getPath());
                    pathState = 12;
                }
                break;
            case 12:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 13;
                }
                break;
            case 13: // actually shoot
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        pathState = 14;
                    }
                }
                break;
            case 14: // start intaking from flower
                if (!follower.isBusy() && !PeregrineConfiguration.launcher.isBusy) {
                    PeregrineConfiguration.launcher.isMatchLoaderActive = true;
                    PeregrineConfiguration.launcher.isIntaking = true;
                    follower.follow(shootToWestFlower.getPath());
                    timer.reset();
                    pathState = 15;
                }
                break;
            case 15:
                if (!follower.isBusy()) {
                    timer.reset();
                    pathState = 16;
                }
                break;
            case 16: // intake while shooting
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime + 2.0) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        pathState = 17;
                    }
                }
                break;
            case 17: // park
                if (!follower.isBusy() && !PeregrineConfiguration.launcher.isBusy) {
                    follower.follow(parko.getPath());
                    pathState = 18;
                }
                break;
            case 18: // ensure all motors are shut down
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isLaunching = false;
                    PeregrineConfiguration.launcher.isIntaking = false;
                    PeregrineConfiguration.launcher.isIntakingBackwards = false;
                    PeregrineConfiguration.launcher.isMatchLoaderActive = false;
                    PeregrineConfiguration.launcher.isGateOpen = false;
                    pathState = -1;
                }
                break;
        }
        PeregrineConfiguration.endPose = follower.pose();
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

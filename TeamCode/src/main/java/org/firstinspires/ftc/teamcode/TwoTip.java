package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.*;

@Autonomous(name="(!) Two Tip")
public class TwoTip extends OpMode {
    public static final PoseFactory p = PoseFactory.degrees();
    public static final Pose startPose = p.of(30, 7, 90);

    public static final Pose rightShoot = p.of(58, 23, 180);
    public static final Pose gardenIntake = p.of(7, 7, 180);
    public static final Pose CP_GardenIntake = p.of(78, 4.63, 0);
    public static final Pose shootGarden = p.of(48, 120, 90);
    public static final Pose CP_ShootGarden = p.of(27, 116, 0);
    public static final Pose WestFlowerShoot = p.of(48, 134, 0);
    public static final Pose el_parko = p.of(8, 120, 0);
    public static final Pose CP_el_beep_boop_park = p.of(34, 116, 0);

    private final double cycleTime = 1.2;
    private double targetHeading;

    MaxTurret turret;

    private int pathState = 1;
    Follower follower;
    Point robot;
    ElapsedTime timer;

    public static Route startToShoot = new Route(startPose, rightShoot);
    public static Route shootToGarden = new Route(rightShoot, CP_GardenIntake, gardenIntake);
    public static Route gardenToShoot = new Route(gardenIntake, CP_ShootGarden, shootGarden);
    public static Route shootToWestFlower = new Route(shootGarden, WestFlowerShoot);
    public static Route parko = new Route(WestFlowerShoot, CP_el_beep_boop_park, el_parko);
    @Override
    public void init() {
        PeregrineConfiguration.endPose = el_parko;
        follower = Constants.create(hardwareMap);
        follower.setPose(startPose);
        PeregrineConfiguration.launcher.isMatchLoaderActive = false;
        turret.init(hardwareMap);
    }

    @Override
    public void loop() {
        targetHeading = robot.getY() >= 70 ?
                Math.toDegrees(Math.atan2(
                        PeregrinesTeleOp.RightHive.getY() - robot.getY(),
                        PeregrinesTeleOp.RightHive.getX() - robot.getX()))
                :
                Math.toDegrees(Math.atan2(
                        PeregrinesTeleOp.LeftHive.getY() - robot.getY(),
                        PeregrinesTeleOp.LeftHive.getX() - robot.getX()
                ));

        robot.update(follower.pose().x(), follower.pose().y(), follower.pose().heading());
        turret.update(robot, targetHeading);


        switch (pathState) {
            case 1: // GO TO SHOOT
                if (!follower.isBusy()) {
                    follower.follow(startToShoot.getPath());
                    pathState = 2;
                }
                break;
            case 2: // SHOOT
                if (!follower.isBusy()) {
                    timer.reset();
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        timer.reset();
                        pathState = 3;
                    }
                }
                break;
            case 3: // INTAKE FROM GARDEN
                if (!follower.isBusy()) {
                    PeregrineConfiguration.launcher.isIntaking = true;
                    follower.follow(shootToGarden.getPath());
                    pathState = 4;
                }
                break;
            case 4: // Wait for intake to finish
                if (!follower.isBusy()) {
                    timer.reset();
                    if (timer.milliseconds() >= 250) {
                        pathState = 5;
                    }
                }
                break;
            case 5: // Shoot garden intake
                if (!follower.isBusy()) {
                    follower.follow(gardenToShoot.getPath());
                    pathState = 6;
                }
                break;
            case 6: // actually shoot
                if (!follower.isBusy()) {
                    timer.reset();
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        pathState = 7;
                    }
                }
                break;
            case 7: // start intaking from flower
                if (!follower.isBusy() && !PeregrineConfiguration.launcher.isBusy) {
                    PeregrineConfiguration.launcher.isMatchLoaderActive = true;
                    PeregrineConfiguration.launcher.isIntaking = true;
                    follower.follow(shootToWestFlower.getPath());
                    pathState = 8;
                }
                break;
            case 8: // intake while shooting
                if (!follower.isBusy()) {
                    timer.reset();
                    PeregrineConfiguration.launcher.isLaunching = true;
                    if (timer.seconds() >= cycleTime + 2.0) {
                        PeregrineConfiguration.launcher.isLaunching = false;
                        pathState = 9;
                    }
                }
                break;
            case 9: // park
                if (!follower.isBusy() && !PeregrineConfiguration.launcher.isBusy) {
                    follower.follow(parko.getPath());
                    pathState = 10;
                }
                break;
            case 10: // ensure all motors are shut down
                if (!follower.following()) {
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
}

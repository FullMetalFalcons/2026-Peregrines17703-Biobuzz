package org.firstinspires.ftc.teamcode;

import static com.pedropathing.api.Paths.*;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.*;
import org.firstinspires.ftc.teamcode.purple.*;

public class PeregrinePaths {

    public static final PoseFactory p = PoseFactory.degrees();

    public static Pose lastPose;

    // Poses
    public static final Pose startPose = p.of(30, 7, 90);
    public static final Pose rightShoot = p.of(57, 35, 180);
    public static final Pose leftShoot = p.of(57, 114, 90);
    public static final Pose garden = p.of(8, 8, 180);
    public static final Pose southFlower = p.of(8, 47, 180);
    public static final Pose westFlower = p.of(36, 132, 90);
    public static final Pose parkWest = p.of(9, 120, 0);
    public static final Pose parkEast = p.of(9, 90, 0);

    // Control Points
    public static final Pose CP_garden = p.of(64, 4, 0);
    public static final Pose CP_leftShoot_southFlower = p.of(31, 48, 0);
    public static final Pose CP_rightShoot_southFlower = p.of(72, 0, 0);
    public static final Pose CP_leftShoot_westFlower = p.of(63, 104, 0);
    public static final Pose CP_rightShoot_westFlower = p.of(42, 104, 0);
    public static final Pose CP_rightShoot_eastPark = p.of(8, 60, 0);
    public static final Pose CP_rightShoot_westPark = p.of(70, 141, 0);
    // Paths

    public static Route startToLeftShoot = new Route(startPose, leftShoot);
    public static Route leftShootToGarden = new Route(leftShoot, CP_garden, garden);
    public static Route leftShootToSouthFlower = new Route(leftShoot, CP_leftShoot_southFlower, southFlower);
    public static Route rightShootToSouthFlower = new Route(rightShoot, CP_rightShoot_southFlower, southFlower);
    public static Route leftShootToWestFlower = new Route(leftShoot, CP_leftShoot_westFlower, westFlower);
    public static Route rightShootToWestFlower = new Route(rightShoot, CP_rightShoot_westFlower, westFlower);
    public static Route leftShootToEastPark = new Route(leftShoot, parkEast);
    public static Route leftShootToWestPark = new Route(leftShoot, parkWest);
    public static Route rightShootToEastPark = new Route(rightShoot, CP_rightShoot_eastPark, parkEast);
    public static Route rightShootToWestPark = new Route(rightShoot, CP_rightShoot_eastPark, parkEast);
    public static Route leftShootToRightShoot = new Route(leftShoot, rightShoot);
}

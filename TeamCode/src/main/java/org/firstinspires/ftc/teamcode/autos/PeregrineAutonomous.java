package org.firstinspires.ftc.teamcode.autos;

import static com.pedropathing.ivy.commands.Commands.waitMs;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.hardware.dfrobot.HuskyLens;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.util.ElapsedTime;

import org.firstinspires.ftc.teamcode.PeregrineLauncher;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.purple.Point;
import org.firstinspires.ftc.teamcode.purple.Route;

@Autonomous (name="Modular Autonomous")
public class PeregrineAutonomous extends OpMode {

    Boolean[] presetPollen = {true, true, true};
    /*
    Index 0 - Garden
    Index 1 - Flower A (Against south wall)
    Index 2 - Flower B (Against west wall)
     */

    Route previousPath;
    Follower follower;


    HuskyLens viewer;
    public static boolean isBlueTeam;

    boolean jacobPatrickMorris = false;
    HuskyLens.Block[] blocks;

    public static Pose lastPose = PeregrinePaths.startPose;

    boolean whichSideToParkOnCausePeopleSuck = true;

    boolean isLeft = true;
    boolean hasPollen = false;

    Point robot;

    //Turret turret;
    PeregrineLauncher sys;

    ElapsedTime timer = new ElapsedTime();

    Point loc;
    int curState;

    public void init() {
        follower = Constants.create(hardwareMap);
        follower.setPose(PeregrinePaths.startPose);
        curState = 1;
        viewer = (HuskyLens) hardwareMap.get("huskyLens");
        blocks = viewer.blocks();
        loc = new Point(follower.pose().x(), follower.pose().y(), Math.toDegrees(follower.pose().heading()));
        //turret.init(hardwareMap, loc);
        sys.init(hardwareMap);
    }

    public void init_loop() {
        if (!jacobPatrickMorris && gamepad2.aWasPressed()) {
            whichSideToParkOnCausePeopleSuck = !whichSideToParkOnCausePeopleSuck;
        }
        if (!jacobPatrickMorris && gamepad2.bWasPressed()) {
            isBlueTeam = !isBlueTeam;
        }
        if (gamepad2.backWasPressed()) {
            jacobPatrickMorris = true;
        }

        telemetry.addData("Park East", whichSideToParkOnCausePeopleSuck);
        telemetry.addData("Blue Team", isBlueTeam);
        telemetry.addData("Locked", jacobPatrickMorris);
    }

    public void start() {
        timer.reset();
    }

    public void loop() {
        blocks = viewer.blocks();
        switch (curState) {
            case 1:
                if (!follower.isBusy()) {
                    follower.follow(PeregrinePaths.startToLeftShoot.getPath());
                    curState = 2;
                }
            case 2: // SHOOT CASE!
                if (!follower.isBusy()) {
                    if (timer.seconds() <= 5) {
                        curState = 4;
                        sys.isLaunching= false;
                        sys.isIntaking = false;
                    } else {
                        if (isInView(blocks)) {
                            sys.isLaunching = true;
                            waitMs(2000);
                            sys.isLaunching = false;
                            sys.isIntaking = false;
                            curState = 3;
                        }
                        else {
                            if (isLeft) {
                                follower.follow(PeregrinePaths.leftShootToRightShoot.getPath());
                            }
                            else {
                                follower.follow(PeregrinePaths.leftShootToRightShoot.getReversePath());
                            }
                        }
                    }
                }
            case 3: // FIND ROUTE AND RUN THAT ROUTE CASE!
                if (!sys.isBusy && !follower.isBusy()) {
                    if (!hasPollen) {
                        if (isLeft) {
                            if (presetPollen[0] == true) {
                                sys.isIntaking = true;
                                previousPath = PeregrinePaths.leftShootToGarden;
                                presetPollen[0] = false;
                                hasPollen = true;
                                follower.follow(PeregrinePaths.leftShootToGarden.getPath());
                            } else if (presetPollen[1] == true) {
                                sys.isIntaking = true;
                                previousPath = PeregrinePaths.leftShootToSouthFlower;
                                presetPollen[1] = false;
                                hasPollen = true;
                                follower.follow(PeregrinePaths.leftShootToSouthFlower.getPath());
                            } else if (presetPollen[2] == true) {
                                sys.isIntaking = true;
                                previousPath = PeregrinePaths.leftShootToWestFlower;
                                presetPollen[2] = false;
                                follower.follow(PeregrinePaths.leftShootToWestFlower.getPath());
                            } else {
                                curState = 4;
                            }
                        }

                        if (!isLeft) {
                            if (presetPollen[1] == true) {
                                sys.isIntaking = true;
                                previousPath = PeregrinePaths.rightShootToSouthFlower;
                                presetPollen[1] = false;
                                hasPollen = true;
                                follower.follow(PeregrinePaths.rightShootToSouthFlower.getPath());
                            } else if (presetPollen[2] == true) {
                                sys.isIntaking = true;
                                previousPath = PeregrinePaths.rightShootToWestFlower;
                                presetPollen[2] = false;
                                follower.follow(PeregrinePaths.rightShootToWestFlower.getPath());
                            } else {
                                curState = 4;
                            }
                        }
                    }
                    if (hasPollen) {
                        sys.isIntaking = false;
                        sys.isLaunching = false;
                        follower.follow(previousPath.getReversePath());
                        curState = 2;
                    }
                }
                break;
            case 4:
                if (!follower.isBusy() && !sys.isBusy) {
                    if (isLeft) {
                        if (whichSideToParkOnCausePeopleSuck) {
                            follower.follow(PeregrinePaths.leftShootToEastPark.getPath());
                        } else if (!whichSideToParkOnCausePeopleSuck) {
                            follower.follow(PeregrinePaths.leftShootToWestPark.getPath());
                        }
                    } else if (!isLeft) {
                        if (whichSideToParkOnCausePeopleSuck) {
                            follower.follow(PeregrinePaths.rightShootToEastPark.getPath());
                        } else if (!whichSideToParkOnCausePeopleSuck) {
                            follower.follow(PeregrinePaths.rightShootToWestPark.getPath());
                        }
                    }

                    lastPose = previousPath.getEndPose();
                    curState = -1;
                }

        }

        loc.update(follower.pose().x(), follower.pose().y(), Math.toDegrees(follower.pose().heading()));
        //sys.update(turret.getDistance(loc));
        //turret.loop(loc);
    }


    public boolean isInView(HuskyLens.Block[] blocks) {
        if (isBlueTeam) {
            if (blocks[0].id == 38 || blocks[0].id == 39 || blocks[0].id == 40 || blocks[0].id == 41) {
                isLeft = false;
                return true;
            }
            if (blocks[0].id == 42 || blocks[0].id == 43 || blocks[0].id == 44 || blocks[0].id == 45) {
                isLeft = true;
                return true;
            } else {
                isLeft = !isLeft;
                return false;
            }
        }
        if (!isBlueTeam) { // TODO ADD THE CORRECT IDS
            if (blocks[0].id == 5 || blocks[0].id == 6 || blocks[0].id == 7 || blocks[0].id == 8) {
                isLeft = true;
                return true;
            }
            if (blocks[0].id == 1 || blocks[0].id == 2 || blocks[0].id == 3 || blocks[0].id == 4){
                isLeft = false;
                return true;
            }

            else {
                isLeft = !isLeft;
                return false;
            }
        }
        else {
            return false;
        }
    }
}

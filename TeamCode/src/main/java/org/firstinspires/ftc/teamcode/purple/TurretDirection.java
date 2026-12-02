package org.firstinspires.ftc.teamcode.purple;

public class TurretDirection {
    private double distance;
    private boolean isDead;
    private boolean isLeft;
    private double deadSpot = 180.0;

    public TurretDirection(boolean isLeft) {
        isDead = false;
        distance = 0.0;
        this.isLeft = isLeft;
    }

    public void update(double current, double wanted, double robot) {
        current = equalize(current);
        wanted = equalize(wanted);
        deadSpot = robot + 90.0;

        if (!isLeft) {
            distance = wanted-current;
            isDead = (current > deadSpot && deadSpot > current + distance);
        }
        if (isLeft) {
            distance = (360 + wanted) - current;
            isDead = (current < deadSpot && deadSpot < current + distance);
        }
    }

    public boolean isDead() {
        return isDead;
    }
    public double getDistance() {
        return distance;
    }
    private double equalize(double angle) {
        while (angle >= 360) {
            angle -= 360;
        }
        while (angle < 0) {
            angle += 360;
        }
        return angle;
    }
}

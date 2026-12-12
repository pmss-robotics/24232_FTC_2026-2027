package org.firstinspires.ftc.teamcode.util;

import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.math.Pose;

@Config
public class AimUtil {
    public static double blueScoringX = 83.75, blueScoringY = 85.75;
    public static double blueAudienceX = 83.75, blueAudienceY = 55.75;
    public static double redScoringX = 57.75, redScoringY = 85.75;
    public static double redAudienceX = 57.75, redAudienceY = 55.75;

    public static Pose target(States.Alliance a, Pose currentPose) {
        if (a == States.Alliance.Blue) {
            if (currentPose.y() > 70.75) {
                return new Pose(blueScoringX, blueScoringY);
            } else {
                return new Pose(blueAudienceX, blueAudienceY);
            }
        } else {
            if (currentPose.y() > 70.75) {
                return new Pose(redScoringX, redScoringY);
            } else {
                return new Pose(redAudienceX, redAudienceY);
            }
        }
    }

    public static double radiansTo(States.Alliance a, Pose currentPose) {
        Pose t = target(a, currentPose);
        return Math.atan2(t.y()- currentPose.y(), t.x() - currentPose.y());
    }

}
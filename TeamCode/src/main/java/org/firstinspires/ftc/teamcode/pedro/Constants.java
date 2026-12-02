package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

public class Constants {
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("fl");
        c.frontRightName.set("fr");
        c.backLeftName.set("bl");
        c.backRightName.set("br");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.REVERSE);
        c.manualBrakeMode.set(true);
    });

    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
        c.xPodOffset.set(3.3282575832577206);
        c.yPodOffset.set(-3.076498377041554);
        c.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        c.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.REVERSED);
        c.globalDistanceUnit.set(DistanceUnit.INCH);
        c.offsetUnits.set(DistanceUnit.INCH);
    });

    public static ForesightConfig foresightConfig = new ForesightConfig(
            c -> {
                Controller primaryTranslationalForward = Controller.proportional(0.22880398128387416);
                Controller secondaryTranslationalForward = Controller.proportional(0.08453695732941297);
                Controller primaryTranslationalLateral = Controller.proportional(0.30376246865823);
                Controller secondaryTranslationalLateral = Controller.proportional(0.11223211548656634);

                c.forwardTranslational.set(Controller.piecewise(secondaryTranslationalForward).put(2.5, primaryTranslationalForward));
                c.strafeTranslational.set(Controller.piecewise(secondaryTranslationalLateral).put(2.5, primaryTranslationalLateral));

                c.coast.set(Controller.proportionalFeedforward(0.011469334686883575));
                c.brake.set(Controller.proportionalFeedforward(0.009748934483851038));

                c.headingFeedback.set(Controller.proportional(3.6542511305793806));
                c.headingBrakeCoefficients.set(Vector2D.cartesian(0.059023793962877456, 0.0035768156252747826));

                c.linearBrakeCoefficients.set(Matrix.diag(0.11276559387822153, 0.08180367810260562));
                c.quadraticBrakeCoefficients.set(Matrix.diag(9.137482097972502E-4, 0.0013157550586116137));

                c.maxAchievableForwardVelocity.set(86.31438641303416);
                c.maxAchievableStrafeVelocity.set(73.12528378851073);
                c.naturalForwardDeceleration.set(33.898291683810065);
                c.naturalStrafeDeceleration.set(54.01105030617712);
            }
    );

    public static Follower create(HardwareMap h) {
        // return new Follower(Drivetrain, Localizer, Foresight);
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                null
        );
    }

    public static double inputDeadband = 0.1, velocityDeadband = 0.2, headingkP = 3.6542511305793806;

}
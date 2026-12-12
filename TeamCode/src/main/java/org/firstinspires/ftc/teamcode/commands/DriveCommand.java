package org.firstinspires.ftc.teamcode.commands;


import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.controllers.Controller;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.Follower;
import com.pedropathing.follower.ManualDrive;
import com.pedropathing.utils.Angle;
import com.pedropathing.utils.Control;
import com.pedropathing.utils.Utils;
import com.seattlesolvers.solverslib.command.CommandBase;
import com.seattlesolvers.solverslib.controller.PController;
import com.seattlesolvers.solverslib.geometry.Vector2d;

import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.util.StateTransfer;

import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;

import dev.frozenmilk.util.collections.Cons;

public class DriveCommand extends CommandBase {
    private final DriveSubsystem drive;
    private final DoubleSupplier lx, ly, rx;
    public static Vector2d inputDirection;
    public static BooleanSupplier lockHeading = () -> false, holdPosition = () -> false;
    public static double targetHeading;
    private final boolean isFieldCentric;

    public DriveCommand(DriveSubsystem drive, DoubleSupplier lx, DoubleSupplier ly, DoubleSupplier rx, boolean isFieldCentric) {
        this.drive = drive;
        this.lx = lx;
        this.ly = ly;
        this.rx = rx;
        this.isFieldCentric = isFieldCentric;
        inputDirection = StateTransfer.alliance.inputDirection();
    }

    @Override
    public void initialize() {
        drive.follower.manual(DrivePowers.zero());
    }
    @Override
    public void execute() {
        driveHold(holdPosition.getAsBoolean(), headingLock(lockHeading.getAsBoolean(), fieldCentric(isFieldCentric), targetHeading));

        drive.follower.update();
    }

    private DrivePowers fieldCentric(boolean enable) {
        if(enable) {
            return ManualDrive.fieldCentric(
                    ly.getAsDouble() * inputDirection.getX(),
                    lx.getAsDouble() * inputDirection.getY(),
                    rx.getAsDouble(),
                    drive.follower.pose().heading()
            );
        } else {
            return new DrivePowers(
                    ly.getAsDouble() * inputDirection.getX(),
                    lx.getAsDouble() * inputDirection.getY(),
                    rx.getAsDouble()
            );
        }
    }

    private DrivePowers headingLock(boolean enable, DrivePowers motion, double heading) {
        if (enable) {
            return headingLock(
                    drive.follower,
                    Constants.foresightConfig.headingFeedback.get(),
                    motion,
                    heading,
                    Constants.foresightConfig.headingBrakeCoefficients.get().x(),
                    Constants.foresightConfig.headingBrakeCoefficients.get().y(),
                    Constants.headingLockStrength
            );
        } else return motion;
    }

    /** Implements a heading lock using a predictive model of heading to calculate a turn power based on the targetHeading and current heading. */
    public static DrivePowers headingLock(
            Follower follower,
            Controller headingFeedback,
            DrivePowers powers,
            double targetHeading,
            double headingLinear,
            double headingQuadratic,
            double strength) {
        double angularVel = follower.velocity().omega;
        double brakeDist =
                headingLinear * angularVel + headingQuadratic * angularVel * angularVel * Math.signum(angularVel);
        double headingError =
                Angle.normalizeSigned(targetHeading - follower.pose().heading());
        double error = Angle.normalizeSigned(headingError - brakeDist);
        double power = headingFeedback.calculate(0, error) * strength;
        power = Control.clampBrakingPower(power, angularVel, 0.3);
        return new DrivePowers(powers.forward(), powers.strafe(), power);
    }

    private void driveHold(boolean hold, DrivePowers motion) {
        if (hold) {
            ManualDrive.driveOrHold(drive.follower, motion, Constants.inputDeadband, Constants.velocityDeadband);
        } else {
            drive.follower.manual(motion);
        }
    }
}

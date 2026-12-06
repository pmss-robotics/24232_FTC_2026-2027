package org.firstinspires.ftc.teamcode.commands;


import com.acmerobotics.dashboard.config.Config;
import com.pedropathing.controllers.Controller;
import com.pedropathing.drivetrain.DrivePowers;
import com.pedropathing.follower.ManualDrive;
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
    public static Controller headingController;
    private final boolean isFieldCentric;

    public DriveCommand(DriveSubsystem drive, DoubleSupplier lx, DoubleSupplier ly, DoubleSupplier rx, boolean isFieldCentric) {
        this.drive = drive;
        this.lx = lx;
        this.ly = ly;
        this.rx = rx;
        this.isFieldCentric = isFieldCentric;
        inputDirection = StateTransfer.alliance.inputDirection();
        headingController = Controller.proportional(Constants.headingkP);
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
//        if (enable) {
//            return ManualDrive.headingLock(drive.follower, headingController, motion, heading);
//        } else
        return motion;
    }

    private void driveHold(boolean hold, DrivePowers motion) {
//        if (hold) {
//            ManualDrive.driveOrHold(drive.follower, motion, Constants.inputDeadband, Constants.velocityDeadband);
//        } else {
            drive.follower.manual(motion);
//        }
    }
}

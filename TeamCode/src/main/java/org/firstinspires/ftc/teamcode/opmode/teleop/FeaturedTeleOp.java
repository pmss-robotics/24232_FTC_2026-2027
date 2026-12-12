package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.MultipleTelemetry;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.RunCommand;
import com.seattlesolvers.solverslib.command.button.GamepadButton;
import com.seattlesolvers.solverslib.gamepad.GamepadEx;
import com.seattlesolvers.solverslib.gamepad.GamepadKeys;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.commands.DriveCommand;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.FlywheelSubsystem;
import org.firstinspires.ftc.teamcode.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.util.AimUtil;
import org.firstinspires.ftc.teamcode.util.LoopTimer;
import org.firstinspires.ftc.teamcode.util.States;
import org.firstinspires.ftc.teamcode.util.States.*;

@Config
@TeleOp
public class FeaturedTeleOp extends CommandOpMode {
    GamepadEx driver1, driver2;
    DriveSubsystem drive;
    FlywheelSubsystem flywheel;
    IntakeSubsystem intake;
    LoopTimer timer;

    public static double driveMult = 1;
    public static double turnMult = 1;
    public static double lowTarget = 1750, midTarget=2250, highTarget = 2750; //maximum high-target value = ~5800

    public int dpadX = 0, dpadY = 0;

    @Override
    public void initialize() {
        // Add FTCDashboard telemetry to telemetry
        telemetry = new MultipleTelemetry(telemetry, FtcDashboard.getInstance().getTelemetry());

        // Extend default methods on gamepads
        driver1 = new GamepadEx(gamepad1);
        driver2 = new GamepadEx(gamepad2);

        // Loop Timer Module
        timer = new LoopTimer(telemetry, "Main");
        Robot.getInstance().initSimple(hardwareMap, telemetry);


        // Initialize Subsystems
        drive = new DriveSubsystem(Constants.create(hardwareMap), Pose.zero(), telemetry);
        flywheel = new FlywheelSubsystem(hardwareMap, telemetry);
        intake = new IntakeSubsystem(hardwareMap, telemetry);

        flywheel.setVelocity(0);

        intake.setDefaultCommand(new RunCommand(() -> intake.setCorrected(-driver2.getLeftY()), intake));

        DriveCommand driveCommand = new DriveCommand(drive,
                () -> -driver1.getLeftX() * driveMult,
                () -> driver1.getLeftY() * driveMult,
                () -> -driver1.getRightX() * turnMult,
                true);

        new GamepadButton(driver1, GamepadKeys.Button.CROSS)
                .whenReleased(new InstantCommand(() -> drive.follower.setPose(Pose.zero())));


        new GamepadButton(driver2, GamepadKeys.Button.TRIANGLE)
                .toggleWhenPressed(
                        flywheel::stop,
                        ()->flywheel.setVelocity(highTarget)
                );

        new GamepadButton(driver2, GamepadKeys.Button.CIRCLE)
                .toggleWhenPressed(
                        flywheel::stop,
                        ()->flywheel.setVelocity(midTarget)
                );

        new GamepadButton(driver2, GamepadKeys.Button.CROSS)
                .toggleWhenPressed(
                        flywheel::stop,
                        ()->flywheel.setVelocity(lowTarget)
                );
        new GamepadButton(driver2, GamepadKeys.Button.SQUARE)
                .whenPressed(
                        flywheel::reverse
                );

        new GamepadButton(driver1, GamepadKeys.Button.DPAD_UP)
                .whenPressed(() -> dpadX+=1)
                .whenReleased(() -> dpadX-=1);
        new GamepadButton(driver1, GamepadKeys.Button.DPAD_DOWN)
                .whenPressed(() -> dpadX-=1)
                .whenReleased(() -> dpadX+=1);
        new GamepadButton(driver1, GamepadKeys.Button.DPAD_LEFT)
                .whenPressed(() -> dpadY+=1)
                .whenReleased(() -> dpadY-=1);
        new GamepadButton(driver1, GamepadKeys.Button.DPAD_RIGHT)
                .whenPressed(() -> dpadY-=1)
                .whenReleased(() -> dpadY+=1);


        DriveCommand.lockHeading = () -> {
            if (dpadX!=0 || dpadY!=0) {
                DriveCommand.targetHeading = angleOfDpad();
                return true;
            }
//            else if (driver1.getTrigger(GamepadKeys.Trigger.RIGHT_TRIGGER) > 0.5) {
//                DriveCommand.targetHeading = AimUtil.radiansTo(Alliance.Red, drive.follower.pose());
//                return true;
//            }
            return false;
        };

        DriveCommand.holdPosition = () -> !driver1.isDown(GamepadKeys.Button.RIGHT_BUMPER) && !driver1.isDown(GamepadKeys.Button.A);

        schedule(driveCommand);
    }

    public double angleOfDpad() {
        return Math.atan2(dpadY, dpadX);
    }
}

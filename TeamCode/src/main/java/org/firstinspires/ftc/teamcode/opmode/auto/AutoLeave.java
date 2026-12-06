package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.Paths;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;
import com.skeletonarmy.marrow.prompts.MessagePrompt;
import com.skeletonarmy.marrow.prompts.OptionPrompt;
import com.skeletonarmy.marrow.prompts.Prompter;
import com.skeletonarmy.marrow.prompts.ValuePrompt;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.util.LoopTimer;
import org.firstinspires.ftc.teamcode.util.States;

@Autonomous
public class AutoLeave extends CommandOpMode {
    DriveSubsystem drive;
    LoopTimer loopTimer;
    public States.RobotRunMode runMode = States.RobotRunMode.Auto;

    private Prompter prompter;

    @Override
    public void initialize() {
        super.reset();

        drive = new DriveSubsystem(Constants.create(hardwareMap), Pose.zero(), telemetry);
        prompter = new Prompter(this);
        Robot.getInstance().initSimple(hardwareMap, telemetry);

        prompter.prompt("delay", new ValuePrompt<>("Select Start Delay (ms)", Long.class, 0L, 24500L, 15000L, 1000L))
                .prompt("side", new OptionPrompt<>("Is the robot on the left or right?", StartPosition.class))
                .prompt(new MessagePrompt("MAKE SURE ROBOT IS STATIONARY"))
                .onComplete(this::create_paths);
    }

    public void initialize_loop() {
        prompter.run();
    }

    public void create_paths() {
        StartPosition side = prompter.get("side");
        if (side.equals(StartPosition.Left)) {
            drive.follower.setPose(startL);
        } else if (side.equals(StartPosition.Right)) {
            drive.follower.setPose(startR);
        }
        schedule(
                new SequentialCommandGroup(
                    new WaitUntilCommand(this::isStarted),
                    new WaitCommand(prompter.get("delay")),

                    new FollowPathCommand(drive.follower, path1(side))
                )
        );
    }
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose startL = poseFactory.of(9, 132.5, 0);
    private final Pose startR = poseFactory.of(9, 63, 0);

    private final Pose point1 = poseFactory.of(11, 120, 0);
    private final Pose point2 = poseFactory.of(11, 90, 0);


    private Path path1(StartPosition start) {
        switch (start) {
            case Left:
                return Paths.line(startL, point1).linear(startL, point1);
            case Right:
                return Paths.line(startR, point2).linear(startR, point2);

        }
        return null;
    }

    private enum StartPosition {
        Left,
        Right
    }
}

package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.Paths;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.command.WaitUntilCommand;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;
import com.skeletonarmy.marrow.prompts.MessagePrompt;
import com.skeletonarmy.marrow.prompts.Prompter;
import com.skeletonarmy.marrow.prompts.ValuePrompt;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.pedro.Constants;
import org.firstinspires.ftc.teamcode.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.util.LoopTimer;
import org.firstinspires.ftc.teamcode.util.States;

@Autonomous
public class AutoPreloadTip extends CommandOpMode {
    DriveSubsystem drive;
    LoopTimer loopTimer;
    public States.RobotRunMode runMode = States.RobotRunMode.Auto;

    private Prompter prompter = new Prompter(this);

    @Override
    public void initialize() {
        super.reset();

        drive = new DriveSubsystem(Constants.create(hardwareMap), Pose.zero(), telemetry);

        Robot.getInstance().initSimple(hardwareMap, telemetry);

        prompter.prompt("delay", new ValuePrompt<>("Select Start Delay (ms)", Long.class, 0L, 24500L, 15000L, 1000L))
                .prompt(new MessagePrompt("MAKE SURE ROBOT IS STATIONARY"))
                .onComplete(this::create_paths);
    }

    public void initialize_loop() {
        prompter.run();
    }

    public void create_paths() {
        schedule(
                new WaitUntilCommand(this::isStarted),

                // Shoot macro

                new WaitCommand(prompter.get("delay")),
                new FollowPathCommand(drive.follower, path1())
        );
    }
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(55.75, 9, 180);
    private final Pose point1 = poseFactory.of(11, 96, -88.0934);
    private final Pose point1Control1 = poseFactory.of(13.2101, 29.6053, 0);

    public Path path1() {
        return Paths.curve(start, point1Control1, point1).reverseTangent();
    }
}

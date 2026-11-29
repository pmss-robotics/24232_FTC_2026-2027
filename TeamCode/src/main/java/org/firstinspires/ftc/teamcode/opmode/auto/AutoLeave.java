package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.api.PoseFactory;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.api.Paths;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.pedroCommand.FollowPathCommand;
import com.skeletonarmy.marrow.prompts.Prompter;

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

    @Override
    public void initialize() {
        super.reset();

        drive = new DriveSubsystem(Constants.create(hardwareMap), Pose.zero(), telemetry);

        Robot.getInstance().initSimple(hardwareMap, telemetry);

        schedule( new FollowPathCommand(drive.follower, path1())

        );
    }
    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(0, 0, 0);
    private final Pose path1 = poseFactory.of(0, 21.75, 0);
    public Path path1() {
        return Paths.line(start, path1).linear(start, path1);
    }
}

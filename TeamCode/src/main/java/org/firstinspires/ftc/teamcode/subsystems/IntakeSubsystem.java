package org.firstinspires.ftc.teamcode.subsystems;

import static com.seattlesolvers.solverslib.util.MathUtils.clamp;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.Command;
import com.seattlesolvers.solverslib.command.InstantCommand;
import com.seattlesolvers.solverslib.command.SequentialCommandGroup;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.command.WaitCommand;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.util.States;

@TeleOp
public class IntakeSubsystem extends SubsystemBase {
    private Telemetry telemetry;

    private Motor base;
    private Motor top;
    private double speed;
    public static long launchDelay = 500, feedDelay = 500;

    private boolean upperSpinning;

    public IntakeSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;

        base = new MotorEx(hardwareMap, "intake1", Motor.GoBILDA.RPM_1150);
        top = new MotorEx(hardwareMap, "intake2", Motor.GoBILDA.RPM_1150);

        base.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        top.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);

        base.setRunMode(Motor.RunMode.RawPower);
        top.setRunMode(Motor.RunMode.RawPower);
        speed = 0;
    }


    public void setCorrected(double input) {
        speed = input * 12d;
        base.set(correctVoltage(speed));
    }

    public void launch() {
        upperSpinning = true;
        top.set(correctVoltage(speed));
    }

    public void slow() {
        upperSpinning = false;
        top.set(0);
    }

    public void hold() {
        if (upperSpinning) {
            launch();
        }

        base.set(correctVoltage(speed));
    }
    public Command launchSequence() {
        return new SequentialCommandGroup(
                new InstantCommand(()->this.setCorrected(12)),
                new InstantCommand(this::launch),
                new WaitCommand(launchDelay),
                new InstantCommand(this::slow),
                new WaitCommand(feedDelay),

                new InstantCommand(this::launch),
                new WaitCommand(launchDelay),
                new InstantCommand(this::slow),
                new WaitCommand(feedDelay),

                new InstantCommand(this::launch),
                new WaitCommand(launchDelay),
                new InstantCommand(this::slow),
                new WaitCommand(feedDelay),

                new InstantCommand(this::launch),
                new WaitCommand(launchDelay),
                new InstantCommand(this::slow),
                new WaitCommand(feedDelay),

                new InstantCommand(()->this.setCorrected(0))
                );
    }

    public double correctVoltage(double value) {
        return clamp(speed / Robot.getInstance().getVoltage(), -1d, 1d);
    }
}

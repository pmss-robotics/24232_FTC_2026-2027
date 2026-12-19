package org.firstinspires.ftc.teamcode.subsystems;

import com.acmerobotics.dashboard.config.Config;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.seattlesolvers.solverslib.command.SubsystemBase;
import com.seattlesolvers.solverslib.controller.PIDFController;
import com.seattlesolvers.solverslib.controller.wpilibcontroller.SimpleMotorFeedforward;
import com.seattlesolvers.solverslib.hardware.motors.Motor;
import com.seattlesolvers.solverslib.hardware.motors.MotorEx;
import com.seattlesolvers.solverslib.hardware.motors.MotorGroup;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.Robot;

@Config
public class FlywheelSubsystem extends SubsystemBase {
    public static double kS = 0.422, kV = 0.00215, kP = 0.00015, kI = 0, kD = 0;
    public static double setpoint, onvalue = 0;

    public boolean initialized = false;
    private double voltage = 0.0, err, ff, fb;
    public MotorGroup flywheels;
    private Telemetry telemetry;
    private PIDFController feedback;
    private SimpleMotorFeedforward feedforward;

    public FlywheelSubsystem(HardwareMap hardwareMap, Telemetry telemetry) {
        this.telemetry = telemetry;


        MotorEx flywheel1 = new MotorEx(hardwareMap, "flywheel1", Motor.GoBILDA.BARE);
        MotorEx flywheel2 = new MotorEx(hardwareMap, "flywheel2", Motor.GoBILDA.BARE);

        flywheels = new MotorGroup(flywheel1, flywheel2);

        flywheels.setZeroPowerBehavior(Motor.ZeroPowerBehavior.BRAKE);
        flywheels.setInverted(true);
        flywheels.setRunMode(Motor.RunMode.RawPower);


        feedback = new PIDFController(kP, kI, kD, 0.0);
        feedforward = new SimpleMotorFeedforward(kS, kV);

        initialized = true;
    }

    private double getPower(double velocity) {
        ff = feedforward.calculate(setpoint);
        fb = feedback.calculate(velocity, setpoint);
        err = setpoint-velocity;
        voltage = ff+fb;
        return voltage / Robot.getInstance().getVoltage();
    }

    public double velocityRPM() {
        return tpsToRPM(flywheels.getVelocity());
    }
    private double tpsToRPM(double ticks) {
        return ticks * 15d / 7d;
    }
    public void setVelocity(double velocity) {
        setpoint = velocity;
    }

    public void stop() {
        setVelocity(0);
    }

    public void reverse() {
        setVelocity(-500);
    }

    public void start() {
        setVelocity(onvalue);
    }
    public void init() {

    }

    public void periodic() {
        if (initialized) {
            // Disable when not tuning
            feedback.setPIDF(kP, kI, kD, 0.0D);
            feedforward = new SimpleMotorFeedforward(kS, kV);


            // Runs PID + Feedforward Control
            flywheels.set(getPower(velocityRPM()));

            // Telemetry
            telemetry.addData("Setpoint (RPM)", setpoint);
            telemetry.addData("Velocity (RPM)", velocityRPM());
            telemetry.addData("Raw Power (V)", voltage);
            telemetry.addData("Output FF", ff);
            telemetry.addData("Output FB", fb);
            telemetry.addData("SP-PV ERR", err);
            telemetry.addData("Closed loop fraction", fb/err);
        }
    }
}

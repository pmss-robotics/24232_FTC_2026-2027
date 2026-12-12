package org.firstinspires.ftc.teamcode.opmode.tuning;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.seattlesolvers.solverslib.command.CommandOpMode;
import com.seattlesolvers.solverslib.command.RunCommand;

import org.firstinspires.ftc.teamcode.Robot;
import org.firstinspires.ftc.teamcode.subsystems.FlywheelSubsystem;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class FlywheelAccelerationProfile extends CommandOpMode {
    private PrintWriter logWriter;
    private final String template = "%d,%d,%d,%d\n";
    private int loopCount = 0;

    @Override
    public void initialize() {
        createLogFile();
        Robot.getInstance().initSimple(hardwareMap, telemetry);

        FlywheelSubsystem flywheel = new FlywheelSubsystem(hardwareMap, telemetry);

        flywheel.initialized = false; // Disable velocity control loop

        schedule(
            new RunCommand(
                    () -> {
                            flywheel.flywheels.set(12 / Robot.getInstance().getVoltage());
                            logMotorVelocity(Robot.getInstance().getVoltage(), flywheel.velocityRPM());
                    }, flywheel
            )
        );
    }

    @Override
    public void end() {
        if (logWriter != null) {
            logWriter.flush();
            logWriter.close();
        }
    }

    private void createLogFile() {
        // 1. Open the file ONCE before the loop starts
        try {
            File dir = new File("/sdcard/FIRST/flywheeldata");
            if (!dir.exists()) {
                dir.mkdirs(); // Create folder if it doesn't exist
            }
            // Appends timestamp so you don't overwrite previous runs
            File logFile = new File(dir, "run_log_" + System.currentTimeMillis() + ".csv");
            logWriter = new PrintWriter(new FileWriter(logFile));

            // Write CSV Column Headers
            logWriter.println("Time,LoopCount,Voltage,SensorValue");
        } catch (IOException e) {
            telemetry.addData("Log Error", e.getMessage());
        }
    }

    private void logMotorVelocity(double voltage, double velocity) {
        if (logWriter != null) {
            logWriter.printf(template, System.nanoTime(), loopCount, (int) voltage*32767, (int) velocity*32767);
        }
    }
}



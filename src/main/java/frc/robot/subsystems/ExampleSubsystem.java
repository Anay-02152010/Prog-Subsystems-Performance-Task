// Copyright (c) FIRST and other WPILib contributors.
// Open Source Software; you can modify and/or share it under the terms of
// the WPILib BSD license file in the root directory of this project.

package frc.robot.subsystems;

import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.configs.TalonFXConfigurator;
import com.ctre.phoenix6.controls.NeutralOut;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.hardware.TalonFX;

import edu.wpi.first.wpilibj.shuffleboard.Shuffleboard;
import edu.wpi.first.wpilibj.shuffleboard.ShuffleboardTab;
import edu.wpi.first.wpilibj2.command.CommandScheduler;
import edu.wpi.first.wpilibj2.command.SubsystemBase;

public class ExampleSubsystem extends SubsystemBase implements Reportable {
  private final TalonFX motor;

  private double desiredSpeed = 0.0;
  private boolean enabled = true;
  private TalonFXConfigurator motorConfigurator;
  private VelocityVoltage velocityRequest;
  private final NeutralOut neutralRequest = new NeutralOut();

  public ExampleSubsystem() {
    motor = new TalonFX(0);
    velocityRequest = new VelocityVoltage(0);

    motorConfigurator = motor.getConfigurator();

    setMotorConfigs();

    velocityRequest = new VelocityVoltage(0);

    CommandScheduler.getInstance().registerSubsystem(this);
  }

  public void setMotorConfigs() {
    TalonFXConfiguration motorConfigs = new TalonFXConfiguration();
    // Add PID / voltage / neutral mode configs here later if needed
  }

  @Override
  public void periodic() {
    if (!enabled) {
      return;
    }

    velocityRequest.Velocity = desiredSpeed;
    motor.setControl(velocityRequest);
  }

  public void setEnabled(boolean enabled) {
    this.enabled = enabled;
    if (!enabled) {
      motor.setControl(neutralRequest);
    }
  }

  public void setTargetSpeed(double speed) {
    desiredSpeed = speed;
  }

  public double getSpeed() {
    return motor.getVelocity().getValueAsDouble();
  }

  public double getTargetSpeed() {
    return desiredSpeed;
  }

  public boolean atSpeed() {
    return motor.getVelocity().getValueAsDouble() > desiredSpeed;
  }

  public void reportToSmartDashboard(LOG_LEVEL priority) {
    // Not required for this assignment
  }

  @Override
  public void initShuffleboard(LOG_LEVEL priority) {
    if (priority == LOG_LEVEL.OFF) {
      return;
    }
    ShuffleboardTab tab = Shuffleboard.getTab("Flywheel");
    switch (priority) {
      case OFF:
        break;
      case ALL:
        tab.addDouble("Velocity", () -> motor.getVelocity().getValueAsDouble());
        tab.addDouble("Supply Current",() -> motor.getSupplyCurrent().getValueAsDouble());
        tab.addDouble("Stator Current",() -> motor.getStatorCurrent().getValueAsDouble());
      case MEDIUM:
      tab.addBoolean("Enabled", () -> enabled);
      tab.addNumber("Target Velocity", ()-> desiredSpeed);
      case MINIMAL:
      tab.addDouble("Voltage",()->motor.getMotorVoltage().getValueAsDouble());
      tab.addDouble("Temperature", () -> motor.getDeviceTemp().getValueAsDouble());
        break;
    }
  }
}

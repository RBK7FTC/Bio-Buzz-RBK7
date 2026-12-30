
package org.firstinspires.ftc.teamcode;

import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Torreta")
@Config
public class SeguidorTorretaServo extends OpMode {

    private Follower follower;

    private DcMotor motorTorreta;

    private final double distanciaCentroServoTorreta = 0.0;

    public static double power = 0;

    public static double currentTicks = 0;



    public static double targetX = 32;

    public static double targetY = 40;

    private final double CARTRIDGE_REDUCTION_3_1 = 84.0/29.0;


    private final double CARTRIDGE_REDUCTION_4_1 = 76.0/21.0;


    private final double CARTRIDGE_REDUCTION_5_1 = 68.0/13.0;


    private final double reduccionTotal = CARTRIDGE_REDUCTION_4_1 * CARTRIDGE_REDUCTION_5_1;

    private final double ticksPorVuelta = 28.0 * reduccionTotal;

    private Telemetry dashboardTelemetry;

    TelemetryPacket   robotPacket = new TelemetryPacket(false);

    class Rotacion{
        double centroX;
        double centroY;
        double angulo;

        Rotacion(double _centroX, double _centroY, double _angulo){
            centroX = _centroX;
            centroY = _centroY;
            angulo = _angulo;
        }
    }
    private void drawCircle(double posicionX,double posicionY, Rotacion rotacion, int radio, String color){
        robotPacket.fieldOverlay()
                .setFill(color)
                .setTranslation(0,-72)
                .fillCircle(72, 72, radio);
    }

    private void drawRectangle(double posicionX, double posicionY, Rotacion rotacion, double ancho, double alto, String color ){
        robotPacket.fieldOverlay()
                .setFill(color)
                .setTranslation(0,0)
                .setRotation(-Math.PI/2)
                .setTranslation(rotacion.centroX, rotacion.centroY)
                .setRotation(rotacion.angulo)
                .setTranslation(-72,72)
                .fillRect(posicionX + ancho/2, -posicionY - alto/2, ancho, alto);
    }

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        motorTorreta = hardwareMap.get(DcMotor.class, "motorTorreta");
        motorTorreta.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motorTorreta.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        motorTorreta.setTargetPosition(0);
        motorTorreta.setMode(DcMotor.RunMode.RUN_TO_POSITION);
        motorTorreta.setPower(1);

        follower.setPose(new Pose(32, 8, Math.toRadians(90)));

        FtcDashboard dashboard = FtcDashboard.getInstance();
        dashboardTelemetry = dashboard.getTelemetry();


    }

    @Override
    public void loop() {
        follower.manual(
                -gamepad1.left_stick_y,
                -gamepad1.left_stick_x,
                gamepad1.right_stick_x
        );

        follower.update();

        Pose robotPose = follower.pose();

        dashboardTelemetry.addData("X: ", robotPose.x());
        dashboardTelemetry.addData("Y: ", robotPose.y());
        dashboardTelemetry.addData("Heading",Math.toDegrees(robotPose.heading()));

        double dxTorretaCentro = Math.cos(robotPose.heading())*distanciaCentroServoTorreta;
        double dyTorretaCentro = Math.sin(robotPose.heading())*distanciaCentroServoTorreta;

        dashboardTelemetry.addData("dxTorretaCentro: ", dxTorretaCentro);
        dashboardTelemetry.addData("dyTorretaCentro: ", dyTorretaCentro);

        double dx = targetX - robotPose.x() - dxTorretaCentro;
        double dy = targetY - robotPose.y() - dyTorretaCentro;

        double robotAngle = Math.atan2(dy, dx);

        dashboardTelemetry.addData("robotAngle: ", Math.toDegrees(robotAngle));

        double turretAngle = robotAngle - robotPose.heading() - Math.PI/2;

        dashboardTelemetry.addData("turretAngle: ", Math.toDegrees(turretAngle));

        turretAngle = Math.atan2(
                Math.sin(turretAngle),
                Math.cos(turretAngle)
        );

        dashboardTelemetry.addData("turretAngle [-PI;PI]: ", Math.toDegrees(turretAngle));

        if(turretAngle<0){
            turretAngle += 2*Math.PI;
        }

        dashboardTelemetry.addData("turretAngle [0;2PI]: ", Math.toDegrees(turretAngle));

        //Calculate target ticks
        int targetTicks = (int) Math.round(turretAngle*ticksPorVuelta/(2*Math.PI));

     //   int limite = (int) Math.round(ticksPorVuelta / 4.0);

       // targetTicks = Math.max(-limite, Math.min(limite, targetTicks));

        //Fix rotation positive direction
        targetTicks = Math.abs(targetTicks-(int)(Math.round(ticksPorVuelta)));




        //Shift revolution start

        targetTicks = targetTicks - (int) ticksPorVuelta/2;

        //Set motor target position
        motorTorreta.setTargetPosition(targetTicks);
        motorTorreta.setMode(DcMotor.RunMode.RUN_TO_POSITION);

        dashboardTelemetry.addData("targetTicks: ", targetTicks);
        currentTicks = motorTorreta.getCurrentPosition();
        dashboardTelemetry.addData("currentTicks", currentTicks);
        power = motorTorreta.getPower();
        dashboardTelemetry.addData("power",power );

        dashboardTelemetry.update();

        robotPacket = new TelemetryPacket();
        robotPacket.fieldOverlay()
                    .drawImage("/images/Field.png", 0,0,144,144);

        drawCircle(0,141, new Rotacion(0,0,0), 5, "green");
        //drawRectangle(robotPose.x(), robotPose.y(), new Rotacion(0, 0, Math.PI/2),18,18,"blue" );
        FtcDashboard dashboard = FtcDashboard.getInstance();

        dashboard.sendTelemetryPacket(robotPacket);

        robotPacket.fieldOverlay().setRotation(-Math.PI/2);

        dashboardTelemetry.update();

    }
}

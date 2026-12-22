package org.firstinspires.ftc.teamcode;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.pedropathing.ivy.Command;
import com.pedropathing.ivy.Scheduler;
import static com.pedropathing.ivy.Scheduler.schedule;
import static com.pedropathing.ivy.groups.Groups.sequential;
import static com.pedropathing.ivy.pedro.PedroCommands.follow;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.pedropathing.paths.interpolator.Interpolator;

import org.firstinspires.ftc.teamcode.pedro.Constants;

@Autonomous(name = "AutoPath", group = "Autonomous")
public class AutonomoVisualizerTest extends LinearOpMode {

    private Follower follower;

    private final PoseFactory poseFactory = PoseFactory.degrees();

    private final Pose start = poseFactory.of(56, 8, 90);
    private final Pose path1 = poseFactory.of(8.75, 7.75, 0);
    private final Pose path1Segment1Start = poseFactory.of(8.75, 7.75, 90);
    private final Pose path1Segment1End = poseFactory.of(8.75, 7.75, 180);
    private final Pose path1Segment2Heading = poseFactory.of(8.75, 7.75, 0);
    private final Pose point2 = poseFactory.of(9.75, 46.75, 0);
    private final Pose point2Control1 = poseFactory.of(45.75, 18.75, 0);
    private final Pose point2Control2 = poseFactory.of(33.75, 45.75, 0);
    private final Pose point3 = poseFactory.of(43.75, 24.75, 0);
    private final Pose point3Control1 = poseFactory.of(18.75, 14.75, 0);

    // Autonomous routine
    public Command autoRoutine() {
        return sequential(
                follow(follower, path1()),
                follow(follower, path2()),
                follow(follower, path3())
        );
    }

    @Override
    public void runOpMode() {
        Scheduler.reset();
        follower = Constants.create(hardwareMap);
        follower.setPose(start);
        follower.update();

        waitForStart();
        schedule(autoRoutine());

        while (opModeIsActive()) {
            follower.update();
            Scheduler.execute();

            telemetry.addData("x", follower.pose().x());
            telemetry.addData("y", follower.pose().y());
            telemetry.addData("heading", follower.pose().heading());

            if (follower.currentPath() != null) {
                telemetry.addData("Current path distance remaining", follower.distanceToEndpoint());
                telemetry.addData("Path number", follower.pathIndex());
            }

            telemetry.update();
        }
    }

    public Path path1() {
        return Paths.line(start, path1).heading(Interpolator.piecewise().until(0.5, Interpolator.linear(path1Segment1Start, path1Segment1End)).until(1, Interpolator.constant(path1Segment2Heading)));
    }

    public Path path2() {
        return Paths.curve(path1, point2Control1, point2Control2, point2).constant(point2);
    }

    public Path path3() {
        return Paths.curve(point2, point3Control1, point3).constant(point3);
    }
}

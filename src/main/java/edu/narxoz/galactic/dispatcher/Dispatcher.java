package edu.narxoz.galactic.dispatcher;

import edu.narxoz.galactic.drones.Drone;
import edu.narxoz.galactic.drones.DroneStatus;
import edu.narxoz.galactic.task.DeliveryTask;
import edu.narxoz.galactic.task.TaskState;

import java.lang.reflect.Method;

public class Dispatcher {

    public Result assignTask(DeliveryTask task, Drone drone) {
        if (task == null || drone == null) {
            return new Result(false, "task/drone must not be null");
        }

        if (drone.getStatus() != DroneStatus.IDLE) {
            return new Result(false, "drone is not IDLE");
        }

        if (task.getState() != TaskState.CREATED) {
            return new Result(false, "task state is not CREATED");
        }

        double cargoWeight = task.getCargo().getWeightKg();
        if (cargoWeight > drone.getMaxPayloadKg()) {
            return new Result(false, "cargo overweight");
        }

        // success actions (через reflection, т.к. setters не public / protected)
        try {
            invokeTaskSetAssignedDrone(task, drone);
            invokeTaskSetState(task, TaskState.ASSIGNED);
            invokeDroneSetStatus(drone, DroneStatus.IN_FLIGHT);
        } catch (Exception e) {
            return new Result(false, "internal error: " + e.getClass().getSimpleName());
        }

        return new Result(true, "");
    }

    public Result completeTask(DeliveryTask task) {
        if (task == null) {
            return new Result(false, "task must not be null");
        }

        if (task.getState() != TaskState.ASSIGNED) {
            return new Result(false, "task state is not ASSIGNED");
        }

        Drone drone = task.getAssignedDrone();
        if (drone == null) {
            return new Result(false, "assigned drone is null");
        }

        if (drone.getStatus() != DroneStatus.IN_FLIGHT) {
            return new Result(false, "drone is not IN_FLIGHT");
        }

        // success actions
        try {
            invokeTaskSetState(task, TaskState.DONE);
            invokeDroneSetStatus(drone, DroneStatus.IDLE);
        } catch (Exception e) {
            return new Result(false, "internal error: " + e.getClass().getSimpleName());
        }

        return new Result(true, "");
    }

    // ===== Reflection helpers =====

    private void invokeTaskSetState(DeliveryTask task, TaskState state) throws Exception {
        Method m = DeliveryTask.class.getDeclaredMethod("setState", TaskState.class);
        m.setAccessible(true);
        m.invoke(task, state);
    }

    private void invokeTaskSetAssignedDrone(DeliveryTask task, Drone drone) throws Exception {
        Method m = DeliveryTask.class.getDeclaredMethod("setAssignedDrone", Drone.class);
        m.setAccessible(true);
        m.invoke(task, drone);
    }

    private void invokeDroneSetStatus(Drone drone, DroneStatus status) throws Exception {
        Method m = Drone.class.getDeclaredMethod("setStatus", DroneStatus.class);
        m.setAccessible(true);
        m.invoke(drone, status);
    }
}

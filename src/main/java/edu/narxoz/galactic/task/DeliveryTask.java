package edu.narxoz.galactic.task;

import edu.narxoz.galactic.bodies.CelestialBody;
import edu.narxoz.galactic.cargo.Cargo;
import edu.narxoz.galactic.drones.Drone;

public class DeliveryTask {

    private final CelestialBody origin;
    private final CelestialBody destination;
    private final Cargo cargo;

    private TaskState state;
    private Drone assignedDrone; // nullable

    public DeliveryTask(CelestialBody origin, CelestialBody destination, Cargo cargo) {
        this.origin = origin;
        this.destination = destination;
        this.cargo = cargo;

        this.state = TaskState.CREATED;   // обязательно старт CREATED
        this.assignedDrone = null;        // обязательно null
    }

    public CelestialBody getOrigin() {
        return origin;
    }

    public CelestialBody getDestination() {
        return destination;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public TaskState getState() {
        return state;
    }

    public Drone getAssignedDrone() {
        return assignedDrone;
    }

    public double estimateTime() {
        if (assignedDrone == null) {
            throw new IllegalStateException("assignedDrone is null");
        }

        double speed = assignedDrone.speedKmPerMin();
        if (speed <= 0) {
            throw new IllegalStateException("drone speed must be > 0");
        }

        return origin.distanceTo(destination) / speed;
    }

    // ВАЖНО: НЕ public! Только Dispatcher должен менять состояние/дрона.
    void setState(TaskState state) {
        this.state = state;
    }

    void setAssignedDrone(Drone drone) {
        this.assignedDrone = drone;
    }
}

package org.example.rideshare.controller;

import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.service.RideService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/driver")
public class DriverRideController {

    private final RideService rideService;

    public DriverRideController(RideService rideService) {
        this.rideService = rideService;
    }

    @GetMapping("/rides/requests")
    public List<RideResponse> getPendingRides() {
        return rideService.getPendingRidesForDriver();
    }

    @PostMapping("/rides/{id}/accept")
    public RideResponse acceptRide(@PathVariable("id") String id) {
        return rideService.acceptRide(id);
    }
}

package org.example.rideshare.controller;

import jakarta.validation.Valid;
import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.service.RideService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class RideController {

    private final RideService rideService;

    public RideController(RideService rideService) {
        this.rideService = rideService;
    }

    @PostMapping("/rides")
    public RideResponse createRide(@Valid @RequestBody CreateRideRequest request) {
        return rideService.requestRide(request);
    }

    @GetMapping("/user/rides")
    public List<RideResponse> getMyRides() {
        return rideService.getUserRides();
    }

    @PostMapping("/rides/{id}/complete")
    public RideResponse completeRide(@PathVariable("id") String id) {
        return rideService.completeRide(id);
    }
}

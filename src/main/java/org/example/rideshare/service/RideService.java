package org.example.rideshare.service;

import org.example.rideshare.dto.CreateRideRequest;
import org.example.rideshare.dto.RideResponse;
import org.example.rideshare.exception.BadRequestException;
import org.example.rideshare.exception.NotFoundException;
import org.example.rideshare.model.Ride;
import org.example.rideshare.model.User;
import org.example.rideshare.repository.RideRepository;
import org.example.rideshare.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RideService {

    private final RideRepository rideRepository;
    private final UserRepository userRepository;

    public RideService(RideRepository rideRepository, UserRepository userRepository) {
        this.rideRepository = rideRepository;
        this.userRepository = userRepository;
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    public RideResponse requestRide(CreateRideRequest request) {
        User user = getCurrentUser();
        if (!"ROLE_USER".equals(user.getRole())) {
            throw new BadRequestException("Only users with ROLE_USER can request rides");
        }
        Ride ride = new Ride();
        ride.setUserId(user.getId());
        ride.setPickupLocation(request.getPickupLocation());
        ride.setDropLocation(request.getDropLocation());
        ride.setStatus("REQUESTED");
        ride.setCreatedAt(new Date());
        ride = rideRepository.save(ride);
        return mapToResponse(ride);
    }

    public List<RideResponse> getUserRides() {
        User user = getCurrentUser();
        return rideRepository.findByUserId(user.getId())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<RideResponse> getPendingRidesForDriver() {
        User driver = getCurrentUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only drivers can view pending rides");
        }
        return rideRepository.findByStatus("REQUESTED")
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public RideResponse acceptRide(String rideId) {
        User driver = getCurrentUser();
        if (!"ROLE_DRIVER".equals(driver.getRole())) {
            throw new BadRequestException("Only drivers can accept rides");
        }
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
        if (!"REQUESTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride must be in REQUESTED state to accept");
        }
        ride.setDriverId(driver.getId());
        ride.setStatus("ACCEPTED");
        ride = rideRepository.save(ride);
        return mapToResponse(ride);
    }

    public RideResponse completeRide(String rideId) {
        User current = getCurrentUser();
        Ride ride = rideRepository.findById(rideId)
                .orElseThrow(() -> new NotFoundException("Ride not found"));
        if (!"ACCEPTED".equals(ride.getStatus())) {
            throw new BadRequestException("Ride must be in ACCEPTED state to complete");
        }
        if (!current.getId().equals(ride.getUserId()) &&
                (ride.getDriverId() == null || !current.getId().equals(ride.getDriverId()))) {
            throw new BadRequestException("You are not allowed to complete this ride");
        }
        ride.setStatus("COMPLETED");
        ride = rideRepository.save(ride);
        return mapToResponse(ride);
    }

    private RideResponse mapToResponse(Ride ride) {
        return new RideResponse(
                ride.getId(),
                ride.getUserId(),
                ride.getDriverId(),
                ride.getPickupLocation(),
                ride.getDropLocation(),
                ride.getStatus(),
                ride.getCreatedAt()
        );
    }
}

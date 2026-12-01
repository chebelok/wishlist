package com.example.wishlist.controller;

import com.example.wishlist.dto.ReservationDTO;
import com.example.wishlist.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReservationApiController {

    private final ReservationService reservationService;

    @PostMapping("/items/{itemId}/reservation")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDTO reserveItem(@PathVariable Long itemId, Authentication authentication) {
        return reservationService.reserveItem(authentication.getName(), itemId);
    }

    @DeleteMapping("/items/{itemId}/reservation")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelReservation(@PathVariable Long itemId, Authentication authentication) {
        reservationService.cancelReservation(authentication.getName(), itemId);
    }

    @GetMapping("/reservations/mine")
    public List<ReservationDTO> getMyReservations(Authentication authentication) {
        return reservationService.getMyReservations(authentication.getName());
    }
}

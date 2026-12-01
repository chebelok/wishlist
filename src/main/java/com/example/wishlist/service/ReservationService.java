package com.example.wishlist.service;

import com.example.wishlist.dto.ReservationDTO;

import java.util.List;

public interface ReservationService {
    ReservationDTO reserveItem(String currentUsername, Long itemId);

    void cancelReservation(String currentUsername, Long itemId);

    List<ReservationDTO> getMyReservations(String currentUsername);
}

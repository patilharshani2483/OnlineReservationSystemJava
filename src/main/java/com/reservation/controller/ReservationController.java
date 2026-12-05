
package com.reservation.controller;

import com.reservation.entity.Reservation;
import com.reservation.repository.TrainRepository;
import com.reservation.service.ReservationService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ReservationController {

    private final ReservationService reservationService;
    private final TrainRepository trainRepository;

    public ReservationController(
            ReservationService reservationService,
            TrainRepository trainRepository) {
        this.reservationService = reservationService;
        this.trainRepository = trainRepository;
    }

    @GetMapping("/reservation")
    public String reservationForm(Model model) {
        if (!model.containsAttribute("reservation")) {
            model.addAttribute("reservation", new Reservation());
        }

        model.addAttribute("trains", trainRepository.findAll());
        return "reservation";
    }

    @GetMapping("/book")
    public String showBookingPage(Model model) {
        if (!model.containsAttribute("reservation")) {
            model.addAttribute("reservation", new Reservation());
        }

        model.addAttribute("trains", trainRepository.findAll());
        return "reservation";
    }

    @PostMapping("/book")
    public String book(
            @Valid @ModelAttribute("reservation") Reservation reservation,
            BindingResult bindingResult,
            Model model) {

        // Validate form fields before booking.
        if (bindingResult.hasErrors()) {
            model.addAttribute("trains", trainRepository.findAll());
            return "reservation";
        }

        try {
            Reservation saved =
                    reservationService.bookReservation(reservation);

            model.addAttribute("reservation", saved);
            return "confirmation";

        } catch (IllegalArgumentException ex) {
            model.addAttribute("businessError", ex.getMessage());
            model.addAttribute("trains", trainRepository.findAll());
            return "reservation";
        }
    }

    @GetMapping("/cancel")
    public String cancelPage(Model model) {
        model.addAttribute("reservation", null);
        return "cancel-reservation";
    }

    @PostMapping("/cancel/fetch")
    public String fetchReservation(
            @RequestParam String pnr,
            Model model) {

        model.addAttribute("searchedPnr", pnr);

        try {
            model.addAttribute(
                    "reservation",
                    reservationService.getReservationByPnr(pnr.trim()));

        } catch (IllegalArgumentException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("reservation", null);
        }

        return "cancel-reservation";
    }

    @PostMapping("/cancel/confirm")
    public String confirmCancellation(
            @RequestParam String pnr,
            @RequestParam(defaultValue = "false") boolean confirmed,
            RedirectAttributes redirectAttributes) {

        if (!confirmed) {
            redirectAttributes.addFlashAttribute(
                    "error", "Cancellation was not confirmed.");
            return "redirect:/cancel";
        }

        try {
            reservationService.cancelReservation(pnr.trim());

            redirectAttributes.addFlashAttribute(
                    "message", "Reservation cancelled successfully.");

        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute(
                    "error", ex.getMessage());
        }

        return "redirect:/cancel";
    }
}

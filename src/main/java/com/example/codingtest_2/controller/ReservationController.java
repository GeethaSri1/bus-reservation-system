package com.example.codingtest_2.controller;

import com.example.codingtest_2.model.Reservation;
import com.example.codingtest_2.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("reservations")
public class ReservationController
{
    @Autowired
    private ReservationService reservationService;

    //adding reservations
    @PostMapping
    public ResponseEntity<Map<String,String>> addReservation( @RequestBody Reservation reservation)
    {
        reservationService.addingbookSeats(reservation);
        Map<String,String> addReservationSeats= new HashMap<>();
        addReservationSeats.put("message","Seats reserved Succesfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(addReservationSeats);
    }

    //partial add
    @PostMapping("/partialAdd")
    public ResponseEntity<Map<String,String>> partialAdd(@RequestBody Reservation reservation, @RequestParam boolean allowPartial)
    {
        Reservation adding = reservationService.partialAdd(reservation,allowPartial);
        Map<String,String> newMap= new HashMap<>();
        newMap.put("message","Reservation added succesfully");
//        newMap.put("reservationId",adding.getId());
//        newMap.put("busNumber",adding.getBusNumber());
//        newMap.put("numberOfSeats",String.valueOf(adding.getNumberOfSeats()));
        return  ResponseEntity.status(HttpStatus.CREATED).body(newMap);
    }

    // get all reservations
    @GetMapping
    public ResponseEntity<List<Reservation>> getaAllBuses()
    {
        List<Reservation> s = reservationService.getAllReservations();
        return ResponseEntity.status(HttpStatus.OK).body(s);
    }

    //get all reservations by bus number
    @GetMapping("/{busNumber}")
    public ResponseEntity<Reservation> getBusByBusNumber(@PathVariable String busNumber)
    {
        Reservation s= reservationService.getReservationsByBusNumber(busNumber);
       return ResponseEntity.status(HttpStatus.OK).body(s);
    }

    // delete a reservation by a bus id
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String,String>> cancelById(@PathVariable String id)
    {
        reservationService.cancelReservations(id);
        Map<String,String> cancellingReservation = new HashMap<>();
        cancellingReservation.put("message","Reservation cancelled successfully");
        return ResponseEntity.status(HttpStatus.OK).body(cancellingReservation);
    }

    // get all most-reserved bus details
    @GetMapping("/most-reserved")
    public ResponseEntity<List<Reservation>> getMostReservedBus()
    {
        List<Reservation> r= reservationService.highestNumberOfReservedSeats();
        return ResponseEntity.status(HttpStatus.OK).body(r);
    }

    // get all reservations by passenger name
//    @GetMapping("/by-passenger/{passengerName}")
//    public ResponseEntity<List<Reservation>> getAllReservationsByPassengerName(@PathVariable String passengerName)
//    {
//        List<Reservation> reservations1= reservationService.getPassengerReservationHistory(passengerName);
//        if(reservations1.isEmpty())
//        {
//            throw new ReservationNotFoundException("No reservations found for these PassengerName" + passengerName);
//        }
//        return ResponseEntity.status(HttpStatus.OK).body(reservations1);
//    }
    @GetMapping("/passenger/{passengerName}")
    public ResponseEntity<Page<Reservation>> getAllReservationsByPassengerName(@PathVariable String passengerName, @RequestParam int page , @RequestParam int size)
    {
        Page<Reservation> reservation1= reservationService.getPassengerReservationHistory(passengerName,page,size);
        return ResponseEntity.status(HttpStatus.OK).body(reservation1);
    }


    // Transfer Reservation Between Buses
    @PutMapping("/{id}/transfer/{newBusNumber}")
    public ResponseEntity<Map<String,String>> transferReservationBetweenBuses(@PathVariable String id, @PathVariable String newBusNumber) {
        Map<String,String> map = new HashMap<>();
        map.put("message","Transferred succesfully");
        String resultMessage = reservationService.transferReservationBetweenBuses(id, newBusNumber).toString();
        map.put("result",resultMessage);
        return ResponseEntity.status(HttpStatus.OK).body(map);
    }

    //bulk cancellation
    @DeleteMapping("/cancelAll/{busNumber}")
    public ResponseEntity<List<Reservation>> bulkCancellation(@PathVariable String busNumber)
    {
        List<Reservation> reservations = reservationService.bulkCancellation(busNumber);
        return ResponseEntity.status(HttpStatus.OK).body(reservations);
    }

    //Updating Number of seats in existing reservation
    @PutMapping("/modifySeats/{busNumber}/newSeats")
    public ResponseEntity<Reservation> updatingNumberOfSeats(@PathVariable String busNumber, @RequestParam int newSeats)
    {
        Reservation reservation = reservationService.updatingNumberOfSeats(busNumber,newSeats);
        return ResponseEntity.status(HttpStatus.OK).body(reservation);
    }


}

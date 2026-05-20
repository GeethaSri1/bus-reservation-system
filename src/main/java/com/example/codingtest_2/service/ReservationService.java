package com.example.codingtest_2.service;

import com.example.codingtest_2.enums.BusReservationStatus;
import com.example.codingtest_2.exception.BusNotFoundException;
import com.example.codingtest_2.exception.ReservationNotFoundException;
import com.example.codingtest_2.exception.SeatsNotAvailableException;
import com.example.codingtest_2.model.Bus;
import com.example.codingtest_2.model.Reservation;
import com.example.codingtest_2.repository.BusRepository;
import com.example.codingtest_2.repository.ReservationRepository;
import com.mongodb.DuplicateKeyException;
import com.mongodb.client.result.UpdateResult;
import com.sun.jdi.request.DuplicateRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class ReservationService {
    @Autowired
    private BusRepository busRepository;
    @Autowired
    private ReservationRepository reservationRepository;
    @Autowired
    private MongoTemplate mongoTemplate;
    @Autowired
    private BusService busService;

    //adding reservation
    public Reservation addingbookSeats(Reservation reservation) {
        Bus bus = busRepository.findByBusNumber(reservation.getBusNumber());
        if (bus == null || bus.isDeleted())
        {
            throw new BusNotFoundException("Bus Not Found");
        }
        LocalDate today = LocalDate.now();
        reservation.setReservationDate(today);

        Optional<Reservation> existing = reservationRepository
                .findByPassengerNameAndBusNumberAndReservationDate(
                        reservation.getPassengerName(),
                        reservation.getBusNumber(),
                        today
                );
        if (existing.isPresent()){
            throw new DuplicateRequestException("Passenger has already booked this bus today");
        }
        if (bus.getAvailableSeats() < reservation.getNumberOfSeats())
        {
            throw new SeatsNotAvailableException("Seats not Available");
        }
        else
        {
            reservation.setNumberOfSeats(bus.getAvailableSeats());
        }
        bus.setAvailableSeats(bus.getAvailableSeats() - reservation.getNumberOfSeats());
        busRepository.save(bus);

        Reservation reservation1 = new Reservation();
        reservation1.setBusNumber(reservation.getBusNumber());
        reservation1.setPassengerName(reservation.getPassengerName());
        reservation1.setNumberOfSeats(reservation.getNumberOfSeats());
        reservation1.setBusReservationStatus(BusReservationStatus.BOOKED);
        reservation1.setDeleted(false);
        reservation1.setReservationDate(today);

        return reservationRepository.save(reservation1);
    }

    // partial add
    public Reservation partialAdd(Reservation reservation,boolean allowPartial)
    {
        Bus bus = busRepository.findByBusNumber(reservation.getBusNumber());
        if(bus==null || bus.isDeleted())
        {
            throw new BusNotFoundException("bus not found ");
        }
        if (bus.getAvailableSeats() < reservation.getNumberOfSeats())
        {
            if(!allowPartial)
            {
                throw new SeatsNotAvailableException("seats not found");
            }
            else {
                reservation.setNumberOfSeats(bus.getAvailableSeats());
            }
        }
        bus.setAvailableSeats(bus.getAvailableSeats() - reservation.getNumberOfSeats());
        busRepository.save(bus);
        return reservationRepository.save(reservation);
    }

    //get reservations
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    //get reservations by Bus Number
    public Reservation getReservationsByBusNumber(String busNumber) {
        return reservationRepository.findByBusNumber(busNumber);
    }

    //cancelOrder by id
    public List<Reservation> cancelReservations(String id) {
        Reservation reservation = reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException("reservation not exist"));
        if (reservation.isDeleted()) {
            throw new ReservationNotFoundException("Reservation is deleted");
        }
        Bus bus = busRepository.findByBusNumber(reservation.getBusNumber());
        bus.setAvailableSeats(bus.getAvailableSeats() + reservation.getNumberOfSeats());
        busRepository.save(bus);

        Reservation reservation1 = new Reservation();
        reservation1.setPassengerName(reservation.getPassengerName());
        reservation1.setBusNumber(reservation.getBusNumber());
        reservation1.setBusReservationStatus(BusReservationStatus.CANCELLED);
        reservation1.setDeleted(true);
        reservationRepository.save(reservation1);

        return reservationRepository.deleteAllById(id);
    }

    //bonus
    public List<Reservation> highestNumberOfReservedSeats() {
        return reservationRepository.findAllBookedReservations();
    }

    //get passenger reservation history
//    public List<Reservation> getPassengerReservationHistory(String passengerName)
//    {
//       return reservationRepository.getPassengerReservationHistory(passengerName);
//    }
    public Page<Reservation> getPassengerReservationHistory(String passengerName, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return reservationRepository.getPassengerReservationHistory(passengerName, pageable);
    }

    // transfer reservation between buses
    public String transferReservationBetweenBuses(String id, String newBusNumber) {
        Reservation reservation = reservationRepository.findById(id).orElseThrow(() -> new ReservationNotFoundException("Reservation not found"));
        Bus oldBus = busRepository.findByBusNumber(reservation.getBusNumber());
        Bus newBus = busRepository.findByBusNumber(newBusNumber);
        if (oldBus == null || oldBus.isDeleted()) {
            throw new BusNotFoundException("old bus not found ");
        }
        if (newBus == null || newBus.isDeleted()) {
            throw new BusNotFoundException("new bus not found");
        }
        if (newBus.getAvailableSeats() < reservation.getNumberOfSeats()) {
            throw new SeatsNotAvailableException("Seats not available");
        }
        oldBus.setAvailableSeats(oldBus.getAvailableSeats() + reservation.getNumberOfSeats());
        newBus.setAvailableSeats(newBus.getAvailableSeats() - reservation.getNumberOfSeats());
        busRepository.save(oldBus);
        busRepository.save(newBus);

        Query query = new Query();
        query.addCriteria(Criteria.where("id").is(id));
        Update update = new Update();
        update.set("busNumber", newBusNumber);
        UpdateResult result = mongoTemplate.updateFirst(query, update, Reservation.class);
        return "transferred successfully to particular bus ";
    }


    //bulk cancellation
    public List<Reservation> bulkCancellation(String busNumber)
    {
        Bus bus= busRepository.findByBusNumber(busNumber);
        List<Reservation> reservation1= reservationRepository.findByIsDeletedFalse();
        for(Reservation reservation : reservation1){
            if(reservation.getBusNumber().equals(busNumber))
            {
                busService.restoreSeats(busNumber, reservation.getNumberOfSeats());
                reservation.setBusReservationStatus(BusReservationStatus.CANCELLED);
                reservation.setDeleted(true);
                reservationRepository.save(reservation);
            }
        }
        return reservation1;
    }

    //Updating Number of seats in existing reservation
    public Reservation updatingNumberOfSeats(String busNumber, int newSeats)
    {
        Reservation reservation = reservationRepository.findByBusNumber(busNumber);
        Bus bus = busRepository.findByBusNumber(reservation.getBusNumber());
        if(reservation == null || reservation.isDeleted())
        {
            throw  new ReservationNotFoundException("Reservation not found by this busNumber" + busNumber);
        }
        if(bus==null || bus.isDeleted())
        {
            throw new BusNotFoundException("Bus not found by this busNumber" + busNumber);
        }
        int oldSeats= reservation.getNumberOfSeats();
        int seatDiff = newSeats-oldSeats;
        if(seatDiff>0)
        {
            busService.reduceSeats(busNumber,seatDiff);
        }
        else if(seatDiff<0)
        {
            busService.restoreSeats(busNumber,seatDiff);
        }
            Query query = new Query();
            query.addCriteria(Criteria.where("busNumber").is(busNumber));
            Update update = new Update();
            update.set("NumberOfSeats", newSeats);
            UpdateResult result = mongoTemplate.updateMulti(query, update, Reservation.class);
            reservation.setNumberOfSeats(newSeats);
            reservationRepository.save(reservation);
            return reservation;
        }
    }




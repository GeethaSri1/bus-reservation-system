package com.example.codingtest_2.repository;

import com.example.codingtest_2.model.Reservation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends MongoRepository<Reservation,String>
{
    //findByBusNumber
    @Query("{'busNumber':?0}")
    public Reservation findByBusNumber(String busNumber);

    //deleteAllById
    @Query("{'_id':?0}")
    List<Reservation> deleteAllById(String id);

    // highestNumberOfReservedSeats
//    @Aggregation(pipeline = {"$match:{status:'BOOKED'}}","{$group:{_id:'$busId',highestnumberofReservedSeats:{$sum:'$reservedSeats'}}}","{$limit:1}"})
//    List<Map<String, Object>> highestNumberOfReservedSeats();
    @Query("{'status': 'BOOKED'}")
    List<Reservation> findAllBookedReservations();

    // getPassengerReservationHistory
//    @Query("{'passengerName':?0}")
//    List<Reservation> getPassengerReservationHistory(String passengerName);
    @Query("{'passengerName':?0}")
   Page<Reservation> getPassengerReservationHistory(String passengerName, Pageable pageable);

    //bulk cancellation
    List<Reservation> findByIsDeletedFalse();

    Optional<Reservation> findByPassengerNameAndBusNumberAndReservationDate(String passengerName, String busNumber, LocalDate today);
}

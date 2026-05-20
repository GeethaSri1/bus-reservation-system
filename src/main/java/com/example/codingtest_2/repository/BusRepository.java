package com.example.codingtest_2.repository;

import com.example.codingtest_2.model.Bus;
import com.example.codingtest_2.model.Reservation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BusRepository extends MongoRepository<Bus, String>
{
    @Query("{'busNumber':?0}")
    Bus findByBusNumber(String busNumber);

    @Query("{'busNumber':?0}")
    Bus deleteByBusNumber(String busNumber);

    @Query(value = "{'$and':[{'source':?0},{'destination':?1},{'availableSeats': {'$gte':2}}]}" ,sort = "{'availableSeats':-1}")
    Optional<List<Bus>> searchByRoute(String source, String destination, Integer min);
}

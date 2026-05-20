package com.example.codingtest_2.service;

import com.example.codingtest_2.exception.BusNotFoundException;
import com.example.codingtest_2.model.Bus;
import com.example.codingtest_2.repository.BusRepository;
import com.mongodb.client.result.UpdateResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class BusService
{
    @Autowired
    private BusRepository busRepository;
    @Autowired
    private MongoTemplate mongoTemplate;

    //adding buses
    public Bus addBus(Bus bus)
    {
        return busRepository.save(bus);
    }

    //getbuses
    public List<Bus> getAllBuses()
    {
        return busRepository.findAll();
    }

    //get buses by number
    public Bus findByBusNumber(String busNumber)
    {
        if(busNumber.equals(busNumber))
        return busRepository.findByBusNumber(busNumber);
        else
        {
            throw new BusNotFoundException("No Bus Found By this Bus Number");
        }
    }

    //updating buses
    public String updateBus(String busNumber, String destination)
    {
        Query query = new Query();
        query.addCriteria(Criteria.where("busNumber").is(busNumber));
        Update update = new Update();
        update.set("destination",destination);
        UpdateResult result = mongoTemplate.updateMulti(query,update,Bus.class);
        return  "Buses details updated successfully" + result;
    }

    //delete buses by number
    public Bus deleteBusByNumber(String busNumber)
    {
        Bus bus = busRepository.deleteByBusNumber(busNumber);
        bus.setDeleted(true);
        return busRepository.save(bus);
    }

    //search By Route
    public List<Bus> searchByRoute(String source, String destination, Integer min)
    {
        return busRepository.searchByRoute(source,destination,min).orElseThrow(() -> new BusNotFoundException("Bus not Found Exception"));
    }


    //restore seats
    public Bus restoreSeats(String busNumber, int totalSeatsRestore)
    {
        Bus bus = findByBusNumber(busNumber);
        bus.setAvailableSeats(bus.getAvailableSeats()+totalSeatsRestore);
    return busRepository.save(bus);
    }

    //reduceSeats
    public Bus reduceSeats(String busNumber, int totalSeatsReduce)
    {
        Bus bus = findByBusNumber(busNumber);
        bus.setAvailableSeats(bus.getAvailableSeats() - totalSeatsReduce);
        return busRepository.save(bus);
    }

}

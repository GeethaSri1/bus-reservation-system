package com.example.codingtest_2.controller;

import com.example.codingtest_2.exception.BusNotFoundException;
import com.example.codingtest_2.model.Bus;
import com.example.codingtest_2.service.BusService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/buses")
public class BusController
{
    @Autowired
    private BusService busService;

    //adding Bueses
    @PostMapping
    public ResponseEntity<Map<String,String>> addBuses(@Valid @RequestBody Bus bus)
    {
        busService.addBus(bus);
        Map<String,String> addedBus= new HashMap<>();
        addedBus.put("message","Bus added Succesfully");
       return ResponseEntity.status(HttpStatus.CREATED).body(addedBus);
    }

    //get All busess
    @GetMapping
    public ResponseEntity<List<Bus>> getaAllBuses()
    {
        List<Bus> s = busService.getAllBuses();
        return ResponseEntity.status(HttpStatus.OK).body(s);
    }

    //get bus by busNumber
    @GetMapping("/{busNumber}")
    public ResponseEntity <Bus> findByBusNumber(@PathVariable String busNumber) throws BusNotFoundException
    {
        Bus orders= busService.findByBusNumber(busNumber);
        return new ResponseEntity<>(orders,HttpStatus.OK);
    }

    //updating bus by bus number to change destination
    @PatchMapping("/{busNumber}/{destination}")
    public ResponseEntity<Map<String,String>> updateBus( @PathVariable String busNumber, @PathVariable String destination)
    {
        String resultMessage = busService.updateBus(busNumber, destination);
        Map<String,String> updatingProduct = new HashMap<>();
        updatingProduct.put("message","Bus details updated succesfully");
        return ResponseEntity.status(HttpStatus.CREATED).body(updatingProduct);
    }

    //softdeleting bus by busNumber
    @DeleteMapping("/{busNumber}")
    public ResponseEntity<Map<String, String>> deleteBusByNumber(@PathVariable String busNumber)
    {
        busService.deleteBusByNumber(busNumber);
        Map<String,String> deletingBus = new HashMap<>();
        deletingBus.put("message","Bus deleted  successfully");
        return ResponseEntity.status(HttpStatus.OK).body(deletingBus);
    }

    //searching bus by route
    @GetMapping("/search")
    public List<Bus> SearchByRoute(@RequestParam String source, @RequestParam String destination, @RequestParam Integer min)
    {
        return busService.searchByRoute(source,destination,min);
    }


}

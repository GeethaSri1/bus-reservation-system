package com.example.codingtest_2.model;

import com.example.codingtest_2.enums.BusReservationStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "Reservation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation
{
    @Id
    private String id;
    @NotNull(message = "BusNumber not be Null")
    @NotBlank(message = "BusNumber not blank")
    private String busNumber;
    @NotNull(message = "PassengerName not be Null")
    @NotBlank(message = "PassengerName not blank")
    private String passengerName;
    @Min(value = 1, message = "Number of seats must be greater than zero")
    private int numberOfSeats;
    private BusReservationStatus busReservationStatus;
    private boolean isDeleted=false;
    private LocalDate reservationDate;

}

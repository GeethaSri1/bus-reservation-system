package com.example.codingtest_2.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "Bus")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Bus
{
    @Id
    private String id;
    @NotNull(message = "BusNumber not be Null")
    @NotBlank(message = "BusNumber not blank")
    private String busNumber;
    @NotNull(message = "Source not be Null")
    @NotBlank(message = "Source not blank")
    private String source;
    @NotNull(message = "Destination not be Null")
    @NotBlank(message = "Destination not blank")
    private String destination;
    @Min(value = 1,message = "total seats should be greater than zero")
    private int totalSeats;
    private int availableSeats;
    private boolean isDeleted = false;


    public void setTotalSeats(int totalSeats) {
        this.totalSeats = totalSeats;
        this.availableSeats=totalSeats;
    }
}

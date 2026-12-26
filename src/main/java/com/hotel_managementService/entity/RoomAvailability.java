package com.hotel_managementService.entity;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "room_availability")
public class RoomAvailability {
	 @Id
	 	@GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer id;
	 
	    @Column(name = "room_no", length = 20, nullable = false)
	    private String roomNo;

	    @Column(name = "checkin", nullable = false)
	    private LocalDate checkin;

	    @Column(name = "checkout", nullable = false)
	    private LocalDate checkout;
	

}

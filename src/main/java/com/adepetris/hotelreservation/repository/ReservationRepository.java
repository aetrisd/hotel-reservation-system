package com.adepetris.hotelreservation.repository;


import com.adepetris.hotelreservation.entity.ReservationEntity;
import org.springframework.data.repository.CrudRepository;

public interface ReservationRepository extends CrudRepository<ReservationEntity, Long> {
}
package com.adepetris.hotelreservation.repository;

import java.util.List;

import com.adepetris.hotelreservation.entity.RoomEntity;
import org.springframework.data.repository.CrudRepository;



public interface RoomRepository extends CrudRepository<RoomEntity, Long> {

	//RoomEntity findById(Long id);
}

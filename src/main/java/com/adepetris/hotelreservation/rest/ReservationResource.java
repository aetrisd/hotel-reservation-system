package com.adepetris.hotelreservation.rest;


import com.adepetris.hotelreservation.convertor.*;
import com.adepetris.hotelreservation.entity.ReservationEntity;
import com.adepetris.hotelreservation.entity.RoomEntity;
import com.adepetris.hotelreservation.model.request.ReservationRequest;
import com.adepetris.hotelreservation.model.response.ReservableRoomResponse;
import com.adepetris.hotelreservation.model.response.ReservationResponse;
//import com.adepetris.hotelreservation.repository.PageableRoomRepository;
import com.adepetris.hotelreservation.repository.ReservationRepository;
import com.adepetris.hotelreservation.repository.RoomRepository;
import org.hibernate.internal.util.ZonedDateTimeComparator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.core.convert.ConversionService;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalUnit;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
@RequestMapping(ResourceConstants.ROOM_RESERVATION_V1)
@CrossOrigin
public class ReservationResource {

    static Properties prop = new Properties();
    static ExecutorService threadService = Executors.newFixedThreadPool(8);
    private static ResponseEntity<String> welcome, welcomeFR;

    @Autowired
    ApplicationContext context;

       // @Autowired
       // PageableRoomRepository pageableRoomRepository;

        @Autowired
        RoomRepository roomRepository;

        @Autowired
        ReservationRepository reservationRepository;

        @Autowired
        ConversionService conversionService;

        @Autowired
        private RoomEntityToReservableRoomResponseConverter converter;

    @RequestMapping(path ="", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public Page<ReservableRoomResponse> getAvailableRooms (
            @RequestParam(value = "checkin")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate checkin,
            @RequestParam(value = "checkout")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
                    LocalDate checkout, Pageable pageable) {


        RoomService roomService=context.getBean(RoomServiceImpl.class);
        ReservationService reservationService=context.getBean(ReservationServiceImpl.class);
        List<RoomEntity> allRooms=roomService.findAll();
        List<ReservationEntity> allReservations=reservationService.findAll();
        for(ReservationEntity reservationEntity: allReservations){
            LocalDate rcheckin=reservationEntity.getCheckin();
            LocalDate rcheckout=reservationEntity.getCheckout();
            if(rcheckin.isBefore(checkin)&&rcheckout.isAfter(checkin))allRooms.remove(reservationEntity.getRoomEntity());
            else if(rcheckin.isAfter(checkin)&&rcheckin.isBefore(checkout)) allRooms.remove(reservationEntity.getRoomEntity());
            else if(rcheckin.isEqual(checkin)) allRooms.remove(reservationEntity.getRoomEntity());
        }
        Page<RoomEntity> page=new PageImpl<>(allRooms);
        return page.map(converter::convert);
    }

    @RequestMapping(path = "/{roomId}", method = RequestMethod.GET, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<RoomEntity> getRoomById(
            @PathVariable
                    Long roomId) {

        Optional<RoomEntity> result  = roomRepository.findById(roomId);
        RoomEntity roomEntity= null;

        if (result.isPresent()) {
            roomEntity= result.get();
        }
        else {
            // we didn't find the employee
            //throw new RuntimeException("Did not find part id - " + theId);
            return null;
        }

        return new ResponseEntity<>(roomEntity, HttpStatus.OK);
    }

    @RequestMapping(path = "", method = RequestMethod.POST, produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReservationResponse> createReservation(
            @RequestBody
            ReservationRequest reservationRequest) {

            ReservationEntity reservationEntity = conversionService.convert(reservationRequest, ReservationEntity.class);
            reservationRepository.save(reservationEntity);
        ReservationService repository=context.getBean(ReservationServiceImpl.class);
            reservationEntity=repository.findLast();
        Optional<RoomEntity> result  = roomRepository.findById(reservationRequest.getRoomId());
        RoomEntity roomEntity= null;

        if (result.isPresent()) {
            roomEntity= result.get();
        }
        else {
            // we didn't find the employee
            //throw new RuntimeException("Did not find part id - " + theId);
            return null;
        }

        roomEntity.addReservationEntity(reservationEntity);
            roomRepository.save(roomEntity);
            reservationEntity.setRoomEntity(roomEntity);

            ReservationResponse reservationResponse =
                    conversionService.convert(reservationEntity, ReservationResponse.class);


            return new ResponseEntity<>(reservationResponse, HttpStatus.CREATED);
       // return new ResponseEntity<>(new ReservationResponse(), HttpStatus.CREATED);
    }

    @RequestMapping(path = "", method = RequestMethod.PUT, produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ReservableRoomResponse> updateReservation(
            @RequestBody
            ReservationRequest reservationRequest) {

        return new ResponseEntity<>(new ReservableRoomResponse(), HttpStatus.OK);
    }

    @RequestMapping(path = "/{reservationId}", method = RequestMethod.DELETE)
    public ResponseEntity<Void> deleteReservation(
            @PathVariable
            long reservationId) {

        return new ResponseEntity<Void>(HttpStatus.NO_CONTENT);
    }

    @RequestMapping(path = "/welcome", method = RequestMethod.GET)
    public ResponseEntity<String> getWelcomeMessage(){
        threadService.execute(() -> {
            try {
                InputStream stream = new ClassPathResource("translation_en_US.properties").getInputStream();
                prop.load(stream);
                welcome = new ResponseEntity<>(prop.getProperty("welcome"), HttpStatus.OK);
            }
            catch (Exception e) {
                welcome = new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
            }
        });
        return welcome;
    }

    @RequestMapping(path = "/welcomeFR", method = RequestMethod.GET)
    public ResponseEntity<String> getWelcomeMessageFR(){
        threadService.execute(() -> {
            try {
                InputStream stream = new ClassPathResource("translation_fr_CA.properties").getInputStream();
                prop.load(stream);
                welcomeFR = new ResponseEntity<>(prop.getProperty("welcome"), HttpStatus.OK);
            }
            catch (Exception e) {
                welcomeFR = new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
            }
        });
        return welcomeFR;
    }

    @RequestMapping(path = "/meetingTimeEST", method = RequestMethod.GET)
    public ResponseEntity<String> getMeetingTimeEST(){
        ZonedDateTime zdt = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).plusMinutes(30).atZone(ZoneId.of("America/New_York"));
        String r = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT).format(zdt) + " EST";
        return new ResponseEntity<>(r, HttpStatus.OK);
    }

    @RequestMapping(path = "/meetingTimeMST", method = RequestMethod.GET)
    public ResponseEntity<String> getMeetingTimeMST(){
        ZonedDateTime zdt = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).plusMinutes(30).atZone(ZoneId.of("America/Denver")).withZoneSameInstant(ZoneId.of("America/New_York"));
        String r = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT).format(zdt) + " MST";
        return new ResponseEntity<>(r, HttpStatus.OK);
    }

    @RequestMapping(path = "/meetingTimeUTC", method = RequestMethod.GET)
    public ResponseEntity<String> getMeetingTimeUTC(){
        ZonedDateTime zdt = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES).plusMinutes(30).atZone(ZoneId.of("UTC")).withZoneSameInstant(ZoneId.of("America/New_York"));
        String r = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.SHORT, FormatStyle.SHORT).format(zdt) + " UTC";
        return new ResponseEntity<>(r, HttpStatus.OK);
    }

}

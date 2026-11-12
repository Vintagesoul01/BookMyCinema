package com.jts.movie.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jts.movie.request.TheaterRequest;
import com.jts.movie.request.TheaterSeatRequest;
import com.jts.movie.services.TheaterService;

@RestController
@RequestMapping("/theater")
public class TheaterController {

	@Autowired
	private TheaterService theaterService;

	@PostMapping("/addNew")
	public ResponseEntity<String> addTheater(@RequestBody TheaterRequest request) {
		try {
			String result = theaterService.addTheater(request);
			return new ResponseEntity<>(result, HttpStatus.CREATED);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@PostMapping("/addTheaterSeat")
	public ResponseEntity<String> addTheaterSeat(@RequestBody TheaterSeatRequest entryDto) {
		try {
			String result = theaterService.addTheaterSeat(entryDto);
			return new ResponseEntity<>(result, HttpStatus.CREATED);
		} catch (Exception e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@org.springframework.web.bind.annotation.GetMapping("/all")
	public ResponseEntity<java.util.List<com.jts.movie.response.TheaterResponse>> getAllTheaters() {
		return ResponseEntity.ok(theaterService.getAllTheaters());
	}

	@org.springframework.web.bind.annotation.GetMapping("/{id}")
	public ResponseEntity<com.jts.movie.response.TheaterResponse> getTheaterById(@org.springframework.web.bind.annotation.PathVariable("id") Integer id) {
		try {
			return ResponseEntity.ok(theaterService.getTheaterById(id));
		} catch (Exception e) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

}


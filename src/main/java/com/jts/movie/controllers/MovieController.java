package com.jts.movie.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jts.movie.request.MovieRequest;
import com.jts.movie.services.MovieService;

@RestController
@RequestMapping("/movie")
public class MovieController {
	
	@Autowired
    private MovieService movieService;

	@PostMapping("/addNew")
	public ResponseEntity<String> addMovie(@RequestBody MovieRequest movieRequest) {
		try {
            String result = movieService.addMovie(movieRequest);
            return new ResponseEntity<>(result, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
	}

	@org.springframework.web.bind.annotation.GetMapping("/all")
	public ResponseEntity<java.util.List<com.jts.movie.response.MovieResponse>> getAllMovies() {
		return ResponseEntity.ok(movieService.getAllMovies());
	}

	@org.springframework.web.bind.annotation.GetMapping("/{id}")
	public ResponseEntity<com.jts.movie.response.MovieResponse> getMovieById(@org.springframework.web.bind.annotation.PathVariable("id") Integer id) {
		try {
			return ResponseEntity.ok(movieService.getMovieById(id));
		} catch (Exception e) {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

}


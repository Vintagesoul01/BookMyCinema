package com.jts.movie.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jts.movie.convertor.MovieConvertor;
import com.jts.movie.entities.Movie;
import com.jts.movie.exceptions.MovieAlreadyExist;
import com.jts.movie.repositories.MovieRepository;
import com.jts.movie.request.MovieRequest;

@Service
public class MovieService {
	
	@Autowired
	private MovieRepository movieRepository;
	
	public String addMovie(MovieRequest movieRequest) {
		Movie movieByName = movieRepository.findByMovieName(movieRequest.getMovieName());
		
		if (movieByName != null && movieByName.getLanguage().equals(movieRequest.getLanguage())) {
			throw new MovieAlreadyExist();
		}
		
		Movie movie = MovieConvertor.movieDtoToMovie(movieRequest);
		
		movieRepository.save(movie);
		return "The movie has been added successfully";
	}

	public java.util.List<com.jts.movie.response.MovieResponse> getAllMovies() {
		return movieRepository.findAll().stream()
				.map(MovieConvertor::movieToMovieResponse)
				.collect(java.util.stream.Collectors.toList());
	}

	public com.jts.movie.response.MovieResponse getMovieById(Integer id) {
		Movie movie = movieRepository.findById(id).orElseThrow(() -> new com.jts.movie.exceptions.MovieDoesNotExists());
		return MovieConvertor.movieToMovieResponse(movie);
	}
}


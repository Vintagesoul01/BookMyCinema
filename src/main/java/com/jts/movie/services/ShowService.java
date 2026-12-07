package com.jts.movie.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.jts.movie.convertor.ShowConvertor;
import com.jts.movie.entities.Movie;
import com.jts.movie.entities.Show;
import com.jts.movie.entities.ShowSeat;
import com.jts.movie.entities.Theater;
import com.jts.movie.entities.TheaterSeat;
import com.jts.movie.enums.SeatType;
import com.jts.movie.exceptions.MovieDoesNotExists;
import com.jts.movie.exceptions.ShowDoesNotExists;
import com.jts.movie.exceptions.TheaterDoesNotExists;
import com.jts.movie.repositories.MovieRepository;
import com.jts.movie.repositories.ShowRepository;
import com.jts.movie.repositories.TheaterRepository;
import com.jts.movie.request.ShowRequest;
import com.jts.movie.request.ShowSeatRequest;

@Service
public class ShowService {

	@Autowired
	private MovieRepository movieRepository;

	@Autowired
	private TheaterRepository theaterRepository;

	@Autowired
	private ShowRepository showRepository;

	public String addShow(ShowRequest showRequest) {
		Show show = ShowConvertor.showDtoToShow(showRequest);

		Optional<Movie> movieOpt = movieRepository.findById(showRequest.getMovieId());

		if (movieOpt.isEmpty()) {
			throw new MovieDoesNotExists();
		}

		Optional<Theater> theaterOpt = theaterRepository.findById(showRequest.getTheaterId());

		if (theaterOpt.isEmpty()) {
			throw new TheaterDoesNotExists();
		}

		Theater theater = theaterOpt.get();
		Movie movie = movieOpt.get();

		show.setMovie(movie);
		show.setTheater(theater);
		show = showRepository.save(show);

		movie.getShows().add(show);
		theater.getShowList().add(show);

		movieRepository.save(movie);
		theaterRepository.save(theater);

		return "Show has been added Successfully";
	}

	public String associateShowSeats(ShowSeatRequest showSeatRequest) throws ShowDoesNotExists {
		Optional<Show> showOpt = showRepository.findById(showSeatRequest.getShowId());

		if (showOpt.isEmpty()) {
			throw new ShowDoesNotExists();
		}

		Show show = showOpt.get();
		Theater theater = show.getTheater();

		List<TheaterSeat> theaterSeatList = theater.getTheaterSeatList();

		List<ShowSeat> showSeatList = show.getShowSeatList();

		System.out.println("Show ID: " + showSeatRequest.getShowId());

		System.out.println("Theater seats count: "
				+ theaterSeatList.size());

		System.out.println("Existing show seats count: "
				+ showSeatList.size());

		for (TheaterSeat theaterSeat : theaterSeatList) {
			ShowSeat showSeat = new ShowSeat();
			showSeat.setSeatNo(theaterSeat.getSeatNo());
			showSeat.setSeatType(theaterSeat.getSeatType());

			if (showSeat.getSeatType().equals(SeatType.CLASSIC)) {
				showSeat.setPrice((showSeatRequest.getPriceOfClassicSeat()));
			} else {
				showSeat.setPrice(showSeatRequest.getPriceOfPremiumSeat());
			}

			showSeat.setShow(show);
			System.out.println("Show seats after association: "
					+ showSeatList.size());
			showSeat.setIsAvailable(Boolean.TRUE);
			showSeat.setIsFoodContains(Boolean.FALSE);

			showSeatList.add(showSeat);
		}

		showRepository.save(show);

		return "Show seats have been associated successfully";
	}

	public List<com.jts.movie.response.ShowResponse> getAllShows() {
		return showRepository.findAll().stream()
				.map(this::mapToShowResponse)
				.collect(java.util.stream.Collectors.toList());
	}

	public List<com.jts.movie.response.ShowResponse> getShowsByMovieId(Integer movieId) {
		return showRepository.findAll().stream()
				.filter(s -> s.getMovie() != null && s.getMovie().getId().equals(movieId))
				.map(this::mapToShowResponse)
				.collect(java.util.stream.Collectors.toList());
	}

	public List<com.jts.movie.response.ShowSeatResponse> getShowSeats(Integer showId) {
		Show show = showRepository.findById(showId).orElseThrow(() -> new ShowDoesNotExists());
		return show.getShowSeatList().stream().map(ss -> com.jts.movie.response.ShowSeatResponse.builder()
				.id(ss.getId())
				.seatNo(ss.getSeatNo())
				.seatType(ss.getSeatType())
				.price(ss.getPrice())
				.isAvailable(ss.getIsAvailable())
				.isFoodContains(ss.getIsFoodContains())
				.build()).collect(java.util.stream.Collectors.toList());
	}

	private com.jts.movie.response.ShowResponse mapToShowResponse(Show show) {
		int total = show.getShowSeatList() != null ? show.getShowSeatList().size() : 0;
		int available = show.getShowSeatList() != null 
				? (int) show.getShowSeatList().stream().filter(s -> Boolean.TRUE.equals(s.getIsAvailable())).count() 
				: 0;

		return com.jts.movie.response.ShowResponse.builder()
				.showId(show.getShowId())
				.showStartTime(show.getTime())
				.showDate(show.getDate())
				.movieId(show.getMovie() != null ? show.getMovie().getId() : null)
				.movieName(show.getMovie() != null ? show.getMovie().getMovieName() : "")
				.theaterId(show.getTheater() != null ? show.getTheater().getId() : null)
				.theaterName(show.getTheater() != null ? show.getTheater().getName() : "")
				.theaterAddress(show.getTheater() != null ? show.getTheater().getAddress() : "")
				.availableSeats(available)
				.totalSeats(total)
				.build();
	}
}


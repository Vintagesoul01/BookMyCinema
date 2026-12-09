package com.jts.movie.services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.HashSet;
import java.util.Set;
import com.jts.movie.convertor.TicketConvertor;
import com.jts.movie.entities.Show;
import com.jts.movie.entities.ShowSeat;
import com.jts.movie.entities.Ticket;
import com.jts.movie.entities.User;
import com.jts.movie.exceptions.SeatsNotAvailable;
import com.jts.movie.exceptions.ShowDoesNotExists;
import com.jts.movie.exceptions.UserDoesNotExists;
import com.jts.movie.repositories.ShowRepository;
import com.jts.movie.repositories.TicketRepository;
import com.jts.movie.repositories.UserRepository;
import com.jts.movie.request.TicketRequest;
import com.jts.movie.response.TicketResponse;
import org.springframework.transaction.annotation.Transactional;
@Service
public class TicketService {

	@Autowired
	private TicketRepository ticketRepository;

	@Autowired
	private ShowRepository showRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private NotificationService notificationService;

	@Transactional(rollbackFor = Exception.class)
	public TicketResponse ticketBooking(TicketRequest ticketRequest) {
		Optional<Show> showOpt = showRepository.findById(ticketRequest.getShowId());

		if (showOpt.isEmpty()) {
			throw new ShowDoesNotExists();
		}

		Optional<User> userOpt = userRepository.findById(ticketRequest.getUserId());

		if (userOpt.isEmpty()) {
			throw new UserDoesNotExists();
		}

		User user = userOpt.get();
		Show show = showOpt.get();

		Boolean isSeatAvailable = isSeatAvailable(show.getShowSeatList(), ticketRequest.getRequestSeats());

		if (!isSeatAvailable) {
			throw new SeatsNotAvailable();
		}

		// count price
		Integer getPriceAndAssignSeats = getPriceAndAssignSeats(show.getShowSeatList(),	ticketRequest.getRequestSeats());

		String seats = listToString(ticketRequest.getRequestSeats());

		Ticket ticket = new Ticket();
		ticket.setTotalTicketsPrice(getPriceAndAssignSeats);
		ticket.setBookedSeats(seats);
		ticket.setUser(user);
		ticket.setShow(show);

		ticket = ticketRepository.save(ticket);

		user.getTicketList().add(ticket);
		show.getTicketList().add(ticket);
		userRepository.save(user);
		showRepository.save(show);

		// Trigger Email Notification
		try {
			notificationService.sendBookingConfirmationEmail(user, show, ticket);
		} catch (Exception e) {
			// Non-blocking log
		}

		return TicketConvertor.returnTicket(show, ticket);
	}

	public List<com.jts.movie.response.BookingDetailResponse> getTicketsByUser(Integer userId) {
		return ticketRepository.findAll().stream()
				.filter(t -> t.getUser() != null && t.getUser().getId().equals(userId))
				.map(this::mapToBookingDetail)
				.collect(java.util.stream.Collectors.toList());
	}

	public com.jts.movie.response.BookingDetailResponse getTicketById(Integer ticketId) {
		Ticket t = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found"));
		return mapToBookingDetail(t);
	}

	@Transactional(rollbackFor = Exception.class)
	public String cancelTicket(Integer ticketId) {
		Ticket ticket = ticketRepository.findById(ticketId).orElseThrow(() -> new RuntimeException("Ticket not found"));
		Show show = ticket.getShow();
		User user = ticket.getUser();

		if (show != null && show.getShowSeatList() != null && ticket.getBookedSeats() != null) {
			List<String> booked = java.util.Arrays.asList(ticket.getBookedSeats().split(","));
			for (ShowSeat ss : show.getShowSeatList()) {
				if (booked.contains(ss.getSeatNo())) {
					ss.setIsAvailable(Boolean.TRUE);
				}
			}
			showRepository.save(show);
		}

		try {
			if (user != null && show != null) {
				notificationService.sendCancellationEmail(user, show, ticket);
			}
		} catch (Exception e) {
			// Non-blocking log
		}

		ticketRepository.delete(ticket);
		return "Ticket #" + ticketId + " has been cancelled successfully. Refund initiated.";
	}

	private com.jts.movie.response.BookingDetailResponse mapToBookingDetail(Ticket t) {
		Show show = t.getShow();
		return com.jts.movie.response.BookingDetailResponse.builder()
				.ticketId(t.getTicketId())
				.movieName(show != null && show.getMovie() != null ? show.getMovie().getMovieName() : "Movie")
				.theaterName(show != null && show.getTheater() != null ? show.getTheater().getName() : "Cinema Hall")
				.theaterAddress(show != null && show.getTheater() != null ? show.getTheater().getAddress() : "")
				.showDate(show != null ? show.getDate() : null)
				.showStartTime(show != null ? show.getTime() : null)
				.bookedSeats(t.getBookedSeats())
				.totalPrice(t.getTotalTicketsPrice())
				.bookedAt(t.getBookedAt())
				.status("CONFIRMED")
				.build();
	}

	private Boolean isSeatAvailable(
			List<ShowSeat> showSeatList,
			List<String> requestSeats) {

		// Reject empty or null seat requests
		if (requestSeats == null || requestSeats.isEmpty()) {
			return false;
		}

		// Reject duplicate seat numbers
		Set<String> requestedSeats = new HashSet<>(requestSeats);

		if (requestedSeats.size() != requestSeats.size()) {
			return false;
		}

		int matchedSeats = 0;

		for (ShowSeat showSeat : showSeatList) {

			if (requestedSeats.contains(showSeat.getSeatNo())) {

				if (!Boolean.TRUE.equals(showSeat.getIsAvailable())) {
					return false;
				}

				matchedSeats++;
			}
		}

		// Every requested seat must exist
		return matchedSeats == requestedSeats.size();
	}

	private Integer getPriceAndAssignSeats(List<ShowSeat> showSeatList, List<String> requestSeats) {
		Integer totalAmount = 0;

		for (ShowSeat showSeat : showSeatList) {
			if (requestSeats.contains(showSeat.getSeatNo())) {
				totalAmount += showSeat.getPrice();
				showSeat.setIsAvailable(Boolean.FALSE);
			}
		}

		return totalAmount;
	}

	private String listToString(List<String> requestSeats) {
		return String.join(",", requestSeats);
	}

}

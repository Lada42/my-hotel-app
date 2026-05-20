package com.example.hotel.entity;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "bookings")
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "bookingId")
    private int bookingId;

    @ManyToOne
    @JoinColumn(name = "roomId", referencedColumnName = "idRoom")
    private Room room;

    @ManyToOne
    @JoinColumn(name = "clientId", referencedColumnName = "idClient")
    private Client client;

    @ManyToOne
    @JoinColumn(name = "userId", referencedColumnName = "idUser")
    private User user;

    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }

    @Column(name = "checkInDate")
    @Temporal(TemporalType.DATE)
    private Date checkIn;

    @Column(name = "checkOutDate")
    @Temporal(TemporalType.DATE)
    private Date checkOut;

    @Column(name = "paymentStatus", nullable = false)
    private String paymentStatus = "NOT_PAID"; // NOT_PAID, PAID

    // constructors, getters, setters
    public Booking() {}
    public Booking(Room room, Client client, Date checkIn, Date checkOut) {
        this.room = room;
        this.client = client;
        this.checkIn = checkIn;
        this.checkOut = checkOut;
    }

    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Date getCheckIn() { return checkIn; }
    public void setCheckIn(Date checkIn) { this.checkIn = checkIn; }
    public Date getCheckOut() { return checkOut; }
    public void setCheckOut(Date checkOut) { this.checkOut = checkOut; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
}
package com.flight.model;

/**
 * Booking - Model class representing a flight booking record.
 */
public class Booking {

    private String bookingId;
    private int    userId;
    private int    flightId;
    private String passengerName;
    private String seatNo;
    private String flightClass;
    private String bookingDate;
    private String status;
    private double amountPaid;

    // Additional joined fields for display
    private String flightNumber;
    private String source;
    private String destination;
    private String departureTime;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Booking() {}

    public Booking(String bookingId, int userId, int flightId,
                   String passengerName, String seatNo, String flightClass,
                   double amountPaid) {
        this.bookingId     = bookingId;
        this.userId        = userId;
        this.flightId      = flightId;
        this.passengerName = passengerName;
        this.seatNo        = seatNo;
        this.flightClass   = flightClass;
        this.amountPaid    = amountPaid;
        this.status        = "Confirmed";
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public String getBookingId()     { return bookingId;     }
    public int    getUserId()        { return userId;        }
    public int    getFlightId()      { return flightId;      }
    public String getPassengerName() { return passengerName; }
    public String getSeatNo()        { return seatNo;        }
    public String getFlightClass()   { return flightClass;   }
    public String getBookingDate()   { return bookingDate;   }
    public String getStatus()        { return status;        }
    public double getAmountPaid()    { return amountPaid;    }
    public String getFlightNumber()  { return flightNumber;  }
    public String getSource()        { return source;        }
    public String getDestination()   { return destination;   }
    public String getDepartureTime() { return departureTime; }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setBookingId(String id)       { this.bookingId     = id;   }
    public void setUserId(int uid)            { this.userId        = uid;  }
    public void setFlightId(int fid)          { this.flightId      = fid;  }
    public void setPassengerName(String name) { this.passengerName = name; }
    public void setSeatNo(String seat)        { this.seatNo        = seat; }
    public void setFlightClass(String fc)     { this.flightClass   = fc;   }
    public void setBookingDate(String date)   { this.bookingDate   = date; }
    public void setStatus(String st)          { this.status        = st;   }
    public void setAmountPaid(double amt)     { this.amountPaid    = amt;  }
    public void setFlightNumber(String fn)    { this.flightNumber  = fn;   }
    public void setSource(String src)         { this.source        = src;  }
    public void setDestination(String dst)    { this.destination   = dst;  }
    public void setDepartureTime(String dt)   { this.departureTime = dt;   }

    /** Pretty-print booking details as a receipt. */
    public void printReceipt() {
        System.out.println("┌" + "─".repeat(50) + "┐");
        System.out.printf("│  %-20s %-27s│%n", "Booking ID:",     bookingId);
        System.out.printf("│  %-20s %-27s│%n", "Passenger:",      passengerName);
        System.out.printf("│  %-20s %-27s│%n", "Flight:",         flightNumber != null ? flightNumber : String.valueOf(flightId));
        System.out.printf("│  %-20s %-27s│%n", "Route:",          (source != null ? source + " → " + destination : "—"));
        System.out.printf("│  %-20s %-27s│%n", "Departure:",      departureTime != null ? departureTime : "—");
        System.out.printf("│  %-20s %-27s│%n", "Seat No:",        seatNo);
        System.out.printf("│  %-20s %-27s│%n", "Class:",          flightClass);
        System.out.printf("│  %-20s ₹%-26.2f│%n", "Amount Paid:", amountPaid);
        System.out.printf("│  %-20s %-27s│%n", "Status:",         status);
        System.out.printf("│  %-20s %-27s│%n", "Booked On:",      bookingDate != null ? bookingDate : "—");
        System.out.println("└" + "─".repeat(50) + "┘");
    }

    @Override
    public String toString() {
        return String.format("Booking{id='%s', passenger='%s', flight=%d, seat='%s', status='%s', paid=₹%.2f}",
                bookingId, passengerName, flightId, seatNo, status, amountPaid);
    }
}

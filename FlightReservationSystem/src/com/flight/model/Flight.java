package com.flight.model;

/**
 * Flight - Model class representing a flight record.
 */
public class Flight {

    private int    flightId;
    private String flightNumber;
    private String airline;
    private String source;
    private String destination;
    private String departureTime;
    private String arrivalTime;
    private int    totalSeats;
    private int    seatsAvailable;
    private double price;
    private String flightClass;
    private String status;

    // ── Constructors ──────────────────────────────────────────────────────────

    public Flight() {}

    public Flight(String flightNumber, String airline, String source, String destination,
                  String departureTime, String arrivalTime, int totalSeats,
                  int seatsAvailable, double price, String flightClass) {
        this.flightNumber   = flightNumber;
        this.airline        = airline;
        this.source         = source;
        this.destination    = destination;
        this.departureTime  = departureTime;
        this.arrivalTime    = arrivalTime;
        this.totalSeats     = totalSeats;
        this.seatsAvailable = seatsAvailable;
        this.price          = price;
        this.flightClass    = flightClass;
        this.status         = "Scheduled";
    }

    // ── Getters ───────────────────────────────────────────────────────────────

    public int    getFlightId()       { return flightId;       }
    public String getFlightNumber()   { return flightNumber;   }
    public String getAirline()        { return airline;        }
    public String getSource()         { return source;         }
    public String getDestination()    { return destination;    }
    public String getDepartureTime()  { return departureTime;  }
    public String getArrivalTime()    { return arrivalTime;    }
    public int    getTotalSeats()     { return totalSeats;     }
    public int    getSeatsAvailable() { return seatsAvailable; }
    public double getPrice()          { return price;          }
    public String getFlightClass()    { return flightClass;    }
    public String getStatus()         { return status;         }

    // ── Setters ───────────────────────────────────────────────────────────────

    public void setFlightId(int id)              { this.flightId       = id;    }
    public void setFlightNumber(String fn)       { this.flightNumber   = fn;    }
    public void setAirline(String a)             { this.airline        = a;     }
    public void setSource(String s)              { this.source         = s;     }
    public void setDestination(String d)         { this.destination    = d;     }
    public void setDepartureTime(String dt)      { this.departureTime  = dt;    }
    public void setArrivalTime(String at)        { this.arrivalTime    = at;    }
    public void setTotalSeats(int ts)            { this.totalSeats     = ts;    }
    public void setSeatsAvailable(int sa)        { this.seatsAvailable = sa;    }
    public void setPrice(double p)               { this.price          = p;     }
    public void setFlightClass(String fc)        { this.flightClass    = fc;    }
    public void setStatus(String st)             { this.status         = st;    }

    /** Formatted single-row display for flight listings. */
    public void printRow() {
        System.out.printf("│ %-8s │ %-12s │ %-12s │ %-12s │ %-16s │ %5d │ ₹%8.2f │%n",
                flightNumber, airline.substring(0, Math.min(12, airline.length())),
                source, destination,
                departureTime.length() > 16 ? departureTime.substring(5, 16) : departureTime,
                seatsAvailable, price);
    }

    @Override
    public String toString() {
        return String.format(
            "Flight #%s | %s | %s → %s | Dep: %s | Seats: %d | ₹%.2f | %s",
            flightNumber, airline, source, destination,
            departureTime, seatsAvailable, price, flightClass);
    }
}

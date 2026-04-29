package com.flight.model;

/**
 * User - Model class representing a registered user.
 */
public class User {

    private int    userId;
    private String name;
    private String email;
    private String password;
    private String phone;

    // ── Constructors ──────────────────────────────────────────────────────────

    public User() {}

    public User(String name, String email, String password, String phone) {
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.phone    = phone;
    }

    public User(int userId, String name, String email, String password, String phone) {
        this.userId   = userId;
        this.name     = name;
        this.email    = email;
        this.password = password;
        this.phone    = phone;
    }

    // ── Getters & Setters ─────────────────────────────────────────────────────

    public int    getUserId()   { return userId;   }
    public String getName()     { return name;     }
    public String getEmail()    { return email;    }
    public String getPassword() { return password; }
    public String getPhone()    { return phone;    }

    public void setUserId(int userId)       { this.userId   = userId;   }
    public void setName(String name)        { this.name     = name;     }
    public void setEmail(String email)      { this.email    = email;    }
    public void setPassword(String pwd)     { this.password = pwd;      }
    public void setPhone(String phone)      { this.phone    = phone;    }

    @Override
    public String toString() {
        return String.format("User{id=%d, name='%s', email='%s', phone='%s'}",
                userId, name, email, phone);
    }
}

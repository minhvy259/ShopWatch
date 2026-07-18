package model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import java.util.Date;

@Entity
@Table(name = "Newsletter")
public class Newsletter {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @Column(name = "email", unique = true, nullable = false)
    private String email;
    
    @Column(name = "subscribed_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date subscribedAt = new Date();

    public Newsletter() {
    }

    public Newsletter(String email) {
        this.email = email;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public Date getSubscribedAt() { return subscribedAt; }
    public void setSubscribedAt(Date subscribedAt) { this.subscribedAt = subscribedAt; }
}

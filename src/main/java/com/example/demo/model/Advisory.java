package com.example.demo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "advisory")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Advisory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "advisory_id")
    private Integer advisoryId;

    @Column(name = "advisory_date", nullable = false)
    private LocalDateTime advisoryDate;

    @Column(name = "topic", nullable = false, length = 255)
    private String topic;

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "type", nullable = false, length = 50)
    private String type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technician_id", nullable = false)
    private User technician;
}

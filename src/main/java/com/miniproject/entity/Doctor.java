package com.miniproject.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;

    private String specialization;

    private String phone;

    private String email;

    private boolean active = true;

    @OneToOne
    @JoinColumn(name = "user_id")
    private AppUser user;
}

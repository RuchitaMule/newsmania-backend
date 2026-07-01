package com.newsmania.service.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "editions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Edition {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer editionId;

    @Column(nullable = false, length = 100, unique = true)
    private String editionName; // e.g., "India", "Maharashtra"
}
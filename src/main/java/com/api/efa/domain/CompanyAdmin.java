package com.api.efa.domain;

import com.api.efa.util.CompanyRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "company_admins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAdmin extends BaseEntity<UUID>{
    
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
    
    @Column(nullable = false, unique = true)
    private String userId;  // Linked to Keycloak user
    
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "company_id", nullable = false)
//    private Company company;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompanyRole role;

    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt;

    @UpdateTimestamp
    private Instant updatedAt;
}

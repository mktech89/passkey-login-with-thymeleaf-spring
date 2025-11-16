package com.mk.passkey.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.annotation.sql.DataSourceDefinition;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "users")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String username;
    private String displayName;
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Credential> credentials = new ArrayList();
    
    // Getters and setters
}
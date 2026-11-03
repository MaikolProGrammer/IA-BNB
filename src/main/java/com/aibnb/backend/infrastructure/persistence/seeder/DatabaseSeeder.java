package com.aibnb.backend.infrastructure.persistence.seeder;

import com.aibnb.backend.infrastructure.persistence.entity.PropertyEntity;
import com.aibnb.backend.infrastructure.persistence.entity.UserEntity;
import com.aibnb.backend.infrastructure.persistence.repository.PropertyRepository;
import com.aibnb.backend.infrastructure.persistence.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PropertyRepository propertyRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public DatabaseSeeder(UserRepository userRepository, PropertyRepository propertyRepository) {
        this.userRepository = userRepository;
        this.propertyRepository = propertyRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            // Credenciales De Prueba
            UserEntity admin = userRepository.save(new UserEntity(
                "admin@system.com",
                passwordEncoder.encode("Admin2026"),
                "System Administrator",
                UserEntity.Role.ROLE_ADMIN
            ));

            UserEntity user = userRepository.save(new UserEntity(
                "user@system.com",
                passwordEncoder.encode("User2026"),
                "Standard User",
                UserEntity.Role.ROLE_USER
            ));

            // 2. Insertar propiedades de prueba iniciales
            propertyRepository.save(new PropertyEntity(
                "Cabaña Campestre en la Montaña",
                "Hermosa cabaña con vista panorámica y chimenea.",
                new BigDecimal("120.00"),
                4.6097, -74.0817,
                "Bogotá, Colombia",
                user
            ));

            propertyRepository.save(new PropertyEntity(
                "Apartamento Moderno Zona Norte",
                "Estudio equipado cerca a centros comerciales.",
                new BigDecimal("85.50"),
                4.7110, -74.0721,
                "Bogotá, Colombia",
                admin
            ));
        }
    }
}
package com.phs;

import com.phs.model.Role;
import com.phs.repository.RoleRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PeopleHealthSolutionsApplication implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private static final Logger LOGGER = LogManager.getLogger(PeopleHealthSolutionsApplication.class);

    public PeopleHealthSolutionsApplication(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public static void main(String[] args) {
        SpringApplication.run(PeopleHealthSolutionsApplication.class, args);
    }

    @Override
    public void run(String... args) {
        LOGGER.info("Checking if roles exist in the RoleRepository...");
        if (!roleRepository.existsByName("ROLE_ADMIN")) {
            Role adminRole = new Role();
            adminRole.setName("ROLE_ADMIN");
            roleRepository.save(adminRole);
            LOGGER.info("ADMIN role created successfully.");
        } else {
            LOGGER.info("ADMIN role already exists.");
        }
        if (!roleRepository.existsByName("ROLE_BUYER")) {
            Role userRole = new Role();
            userRole.setName("ROLE_BUYER");
            roleRepository.save(userRole);
            LOGGER.info("BUYER role created successfully.");
        } else {
            LOGGER.info("BUYER role already exists.");
        }
        if (!roleRepository.existsByName("ROLE_SELLER")) {
            Role userRole = new Role();
            userRole.setName("ROLE_SELLER");
            roleRepository.save(userRole);
            LOGGER.info("SELLER role created successfully.");
        } else {
            LOGGER.info("SELLER role already exists.");
        }
        if (!roleRepository.existsByName("ROLE_HOSPITAL")) {
            Role userRole = new Role();
            userRole.setName("ROLE_HOSPITAL");
            roleRepository.save(userRole);
            LOGGER.info("HOSPITAL role created successfully.");
        } else {
            LOGGER.info("HOSPITAL role already exists.");
        }
        if (!roleRepository.existsByName("ROLE_LAB")) {
            Role userRole = new Role();
            userRole.setName("ROLE_LAB");
            roleRepository.save(userRole);
            LOGGER.info("LAB role created successfully.");
        } else {
            LOGGER.info("LAB role already exists.");
        }
        if (!roleRepository.existsByName("ROLE_DELIVERYMAN")) {
            Role userRole = new Role();
            userRole.setName("ROLE_DELIVERYMAN");
            roleRepository.save(userRole);
            LOGGER.info("DELIVERYMAN role created successfully.");
        } else {
            LOGGER.info("DELIVERYMAN role already exists.");
        }
    }
}

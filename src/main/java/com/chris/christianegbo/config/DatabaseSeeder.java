package com.chris.christianegbo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.chris.christianegbo.model.Customer;
import com.chris.christianegbo.model.Department;
import com.chris.christianegbo.model.FileRecord;
import com.chris.christianegbo.model.User;
import com.chris.christianegbo.repository.CustomerRepository;
import com.chris.christianegbo.repository.DepartmentRepository;
import com.chris.christianegbo.repository.UserRepository;

@Configuration

public class DatabaseSeeder {

    @Bean
    CommandLineRunner initDatabase(CustomerRepository repository, UserRepository userRepository,
            PasswordEncoder passwordEncoder, DepartmentRepository departmentRepository) {
        return args -> {
            String defaultAdminEmail = "krisegbo@gmail.com";
            if (userRepository.findByEmail(defaultAdminEmail).isEmpty()) {
                User admin = new User();
                admin.setFirstName("Christian");
                admin.setLastName("Egbo");
                admin.setEmail(defaultAdminEmail);
                admin.setPassword(passwordEncoder.encode("Admin123!"));
                admin.setRole("ROLE_ADMIN");
                userRepository.save(admin);
                // Load default image from resources/static/asset/pic/dummy.png
                ClassPathResource imgFile = new ClassPathResource("static/asset/pic/dummy.png");
                if (imgFile.exists()) {
                    FileRecord defaultProfileImage = new FileRecord(
                            "dummy.png",
                            "image/png",
                            null,
                            imgFile.getInputStream().readAllBytes()
                    );
                    admin.setProfileImage(defaultProfileImage);
                }
                userRepository.save(admin);
                System.out.println("Default admin created -> Email: " + defaultAdminEmail + " | Password: Admin123!");
            }

            if(departmentRepository.count() == 0){
                System.out.println("--> Seeding initial customer data to SQLite database...");

                Department department1 = new Department();
                department1.setName("Humanity");
                department1.setLocation("Lagos");

                Department department2 = new Department();
                department2.setName("Science");
                department2.setLocation("Abuja");

                Department department3 = new Department();
                department3.setName("Laboratory");
                department3.setLocation("Lagos");

                Department department4 = new Department();
                department4.setName("Mechanics");
                department4.setLocation("Lagos");

                Department department5 = new Department();
                department5.setName("Procurement");
                department5.setLocation("Lagos");

                Department department6 = new Department();
                department6.setName("Sales");
                department6.setLocation("Onitsha");

                Department department7 = new Department();
                department7.setName("Marketing");
                department7.setLocation("Aba");

                Department department8 = new Department();
                department8.setName("Chemical");
                department8.setLocation("Lagos");

                Department department9 = new Department();
                department9.setName("Transport");
                department9.setLocation("Lagos");

                Department department10 = new Department();
                department10.setName("Management");
                department10.setLocation("Lagos");

                Department department11 = new Department();
                department11.setName("Accounting");
                department11.setLocation("Portharcourt");

            }

            // Only seed data if the database table is currently empty
            if (repository.count() == 0) {
                System.out.println("--> Seeding initial customer data to SQLite database...");

                Customer customer1 = new Customer();
                customer1.setName("Alice Johnson");
                customer1.setEmail("alice.j@example.com");
                customer1.setPhone("+1-555-0198");

                Customer customer2 = new Customer();
                customer2.setName("Bob Smith");
                customer2.setEmail("bob.smith@example.com");
                customer2.setPhone("+1-555-0147");

                Customer customer3 = new Customer();
                customer3.setName("Charlie Brown");
                customer3.setEmail("charlie.b@example.com");
                customer3.setPhone("+1-555-0123");

                repository.save(customer1);
                repository.save(customer2);
                repository.save(customer3);

                System.out.println("--> Database seeding complete. 3 records added.");
            } else {
                System.out.println("--> Database already contains records. Skipping data seed.");
            }

        };
    }
}

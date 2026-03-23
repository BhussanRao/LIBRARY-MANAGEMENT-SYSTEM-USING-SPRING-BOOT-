package com.example.library.config;

import com.example.library.entity.Author;
import com.example.library.entity.Book;
import com.example.library.entity.Role;
import com.example.library.entity.User;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.RoleRepository;
import com.example.library.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner initData(RoleRepository roleRepository, UserRepository userRepository, 
                                    AuthorRepository authorRepository, BookRepository bookRepository,
                                    PasswordEncoder passwordEncoder) {
        return args -> {
            if (roleRepository.findByName("ROLE_ADMIN").isEmpty()) {
                Role adminRole = Role.builder().name("ROLE_ADMIN").build();
                roleRepository.save(adminRole);
            }
            if (roleRepository.findByName("ROLE_USER").isEmpty()) {
                Role userRole = Role.builder().name("ROLE_USER").build();
                roleRepository.save(userRole);
            }

            if (userRepository.findByUsername("admin").isEmpty()) {
                Role adminRole = roleRepository.findByName("ROLE_ADMIN").get();
                User admin = User.builder()
                        .username("admin")
                        .password(passwordEncoder.encode("admin123"))
                        .email("admin@library.com")
                        .roles(new HashSet<>(Collections.singletonList(adminRole)))
                        .build();
                userRepository.save(admin);
            }

            if (userRepository.findByUsername("user").isEmpty()) {
                Role userRole = roleRepository.findByName("ROLE_USER").get();
                User user = User.builder()
                        .username("user")
                        .password(passwordEncoder.encode("user123"))
                        .email("user@library.com")
                        .roles(new HashSet<>(Collections.singletonList(userRole)))
                        .build();
                userRepository.save(user);
            }

            if (bookRepository.findAll().isEmpty()) {
                Author author = authorRepository.save(Author.builder().name("J.K. Rowling").build());
                bookRepository.save(Book.builder()
                        .title("Harry Potter and the Sorcerer's Stone")
                        .isbn("9780590353403")
                        .author(author)
                        .totalCopies(5)
                        .availableCopies(5)
                        .build());

                Author author2 = authorRepository.save(Author.builder().name("George Orwell").build());
                bookRepository.save(Book.builder()
                        .title("1984")
                        .isbn("9780451524935")
                        .author(author2)
                        .totalCopies(3)
                        .availableCopies(3)
                        .build());
            }
        };
    }
}

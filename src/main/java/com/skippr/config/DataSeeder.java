package com.skippr.config;

import com.skippr.entity.*;
import com.skippr.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final ApartmentRepository apartmentRepository;
    private final BlockRepository blockRepository;
    private final FlatRepository flatRepository;
    private final ServiceRepository serviceRepository;
    private final SlotRepository slotRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedAdmin();
        seedApartmentAndBlocks();
        seedServices();
        log.info("✅ Seeding complete");
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail("admin@skippr.com")) return;

        User admin = User.builder()
                .name("Admin")
                .email("admin@skippr.com")
                .password(passwordEncoder.encode("123456"))
                .role(User.Role.ADMIN)
                .status(User.UserStatus.APPROVED)
                .isEmailVerified(true)
                .build();
        userRepository.save(admin);
        log.info("Admin seeded: admin@skippr.com / 123456");
    }

    private void seedApartmentAndBlocks() {
        if (apartmentRepository.count() > 0) return;

        Apartment apt = Apartment.builder()
                .name("Skippr Heights")
                .address("123 Main Road, Hyderabad")
                .build();
        apartmentRepository.save(apt);

        List<String> blockNames = List.of("A", "B", "C");
        for (String name : blockNames) {
            Block block = Block.builder().name("Block " + name).apartment(apt).build();
            blockRepository.save(block);

            for (int i = 1; i <= 4; i++) {
                Flat flat = Flat.builder()
                        .flatNumber(name + "0" + i)
                        .block(block)
                        .build();
                flatRepository.save(flat);
            }
        }
        log.info("Apartment, blocks, and flats seeded");
    }

    private void seedServices() {
        if (serviceRepository.count() > 0) return;

        Service gym = Service.builder().name("Gym").description("Fully equipped gym").isActive(true).build();
        Service pool = Service.builder().name("Swimming Pool").description("Olympic-size pool").isActive(true).build();
        Service hall = Service.builder().name("Community Hall").description("Event space for residents").isActive(true).build();
        serviceRepository.saveAll(List.of(gym, pool, hall));

        List<Service> services = serviceRepository.findAll();
        for (Service svc : services) {
            slotRepository.save(Slot.builder().service(svc).startTime(LocalTime.of(6, 0)).endTime(LocalTime.of(8, 0)).maxBookings(10).build());
            slotRepository.save(Slot.builder().service(svc).startTime(LocalTime.of(8, 0)).endTime(LocalTime.of(10, 0)).maxBookings(10).build());
            slotRepository.save(Slot.builder().service(svc).startTime(LocalTime.of(17, 0)).endTime(LocalTime.of(19, 0)).maxBookings(10).build());
            slotRepository.save(Slot.builder().service(svc).startTime(LocalTime.of(19, 0)).endTime(LocalTime.of(21, 0)).maxBookings(10).build());
        }
        log.info("Services and slots seeded");
    }
}

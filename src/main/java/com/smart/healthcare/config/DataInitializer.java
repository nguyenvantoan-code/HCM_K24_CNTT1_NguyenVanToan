package com.smart.healthcare.config;

import com.smart.healthcare.entity.User;
import com.smart.healthcare.entity.UserProfile;
import com.smart.healthcare.entity.Role;
import com.smart.healthcare.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(Role.ADMIN);

            UserProfile profile = new UserProfile();
            profile.setUser(admin);
            profile.setFullName("Quản Trị Viên Hệ Thống");
            profile.setPhoneNumber("0378493288");
            profile.setEmail("admin@smarthealth.com");
            admin.setProfile(profile);

            userRepository.save(admin);
            System.out.println(">>> [HỆ THỐNG] Đã tự động khởi tạo tài khoản Admin tối cao thành công! (admin / admin123)");
        }
    }
}